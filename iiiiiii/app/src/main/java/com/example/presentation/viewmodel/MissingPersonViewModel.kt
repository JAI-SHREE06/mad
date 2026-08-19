package com.example.presentation.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.DuplicateCheckResult
import com.example.ai.DuplicateDetectionEngine
import com.example.ai.FaceDetectionResult
import com.example.ai.FaceRecognitionEngine
import com.example.data.cloudinary.CloudinaryService
import com.example.data.cloudinary.CloudinaryUploadResult
import com.example.data.model.CaseStatus
import com.example.data.model.MissingPerson
import com.example.data.repository.MissingPersonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ReportUiState {
    object Idle : ReportUiState()
    object ProcessingFace : ReportUiState()
    data class FaceCheckDone(val result: FaceDetectionResult) : ReportUiState()
    data class DuplicateWarning(val duplicateResult: DuplicateCheckResult, val pendingPerson: MissingPerson) : ReportUiState()
    object Uploading : ReportUiState()
    data class Success(val person: MissingPerson) : ReportUiState()
    data class Error(val message: String) : ReportUiState()
}

class MissingPersonViewModel(
    private val repository: MissingPersonRepository = MissingPersonRepository(),
    private val faceEngine: FaceRecognitionEngine = FaceRecognitionEngine(),
    private val duplicateEngine: DuplicateDetectionEngine = DuplicateDetectionEngine(),
    private val cloudinaryService: CloudinaryService = CloudinaryService()
) : ViewModel() {

    val cases: StateFlow<List<MissingPerson>> = repository.cases

    private val _reportState = MutableStateFlow<ReportUiState>(ReportUiState.Idle)
    val reportState: StateFlow<ReportUiState> = _reportState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow<CaseStatus?>(null)
    val selectedStatusFilter: StateFlow<CaseStatus?> = _selectedStatusFilter.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setStatusFilter(status: CaseStatus?) {
        _selectedStatusFilter.value = status
    }

    fun checkFace(bitmap: Bitmap) {
        viewModelScope.launch {
            _reportState.value = ReportUiState.ProcessingFace
            val result = faceEngine.detectFace(bitmap)
            _reportState.value = ReportUiState.FaceCheckDone(result)
        }
    }

    fun submitMissingPerson(
        name: String,
        age: Int,
        gender: String,
        description: String,
        location: String,
        latitude: Double,
        longitude: Double,
        dateLastSeen: String,
        contact: String,
        bitmap: Bitmap?,
        reporterId: String,
        reporterName: String,
        forceSubmit: Boolean = false
    ) {
        viewModelScope.launch {
            _reportState.value = ReportUiState.Uploading

            var embedding: List<Float> = emptyList()
            var imageUrl = ""

            if (bitmap != null) {
                // 1. Face detection & embedding extraction
                val faceResult = faceEngine.detectFace(bitmap)
                if (!faceResult.faceDetected && !forceSubmit) {
                    _reportState.value = ReportUiState.Error("No clear face detected. Please provide a clear face photo.")
                    return@launch
                }
                embedding = faceResult.embedding

                // 2. Duplicate detection check
                if (!forceSubmit) {
                    val duplicateCheck = duplicateEngine.checkForDuplicate(
                        name = name,
                        age = age,
                        gender = gender,
                        embedding = embedding,
                        existingCases = cases.value
                    )
                    if (duplicateCheck.isDuplicateDetected) {
                        val pending = MissingPerson(
                            name = name,
                            age = age,
                            gender = gender,
                            description = description,
                            lastKnownLocation = location,
                            latitude = latitude,
                            longitude = longitude,
                            dateLastSeen = dateLastSeen,
                            contactNumber = contact,
                            faceEmbedding = embedding,
                            reportedBy = reporterId,
                            reporterName = reporterName
                        )
                        _reportState.value = ReportUiState.DuplicateWarning(duplicateCheck, pending)
                        return@launch
                    }
                }

                // 3. Cloudinary Upload
                when (val uploadResult = cloudinaryService.uploadImage(bitmap)) {
                    is CloudinaryUploadResult.Success -> {
                        imageUrl = uploadResult.imageUrl
                    }
                    is CloudinaryUploadResult.Error -> {
                        imageUrl = ""
                    }
                }
            }

            val newCase = MissingPerson(
                name = name,
                age = age,
                gender = gender,
                description = description,
                lastKnownLocation = location,
                latitude = latitude,
                longitude = longitude,
                dateLastSeen = dateLastSeen,
                contactNumber = contact,
                imageUrl = imageUrl,
                faceEmbedding = embedding,
                status = CaseStatus.REPORTED,
                reportedBy = reporterId,
                reporterName = reporterName
            )

            val result = repository.addMissingPerson(newCase)
            if (result.isSuccess) {
                _reportState.value = ReportUiState.Success(result.getOrThrow())
            } else {
                _reportState.value = ReportUiState.Error("Failed to submit case to database.")
            }
        }
    }

    fun updateStatus(caseId: String, newStatus: CaseStatus) {
        viewModelScope.launch {
            repository.updateCaseStatus(caseId, newStatus)
        }
    }

    fun getCaseById(caseId: String): MissingPerson? {
        return repository.getCaseById(caseId)
    }

    fun resetReportState() {
        _reportState.value = ReportUiState.Idle
    }
}
