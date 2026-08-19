package com.example.presentation.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.FaceDetectionResult
import com.example.ai.FaceRecognitionEngine
import com.example.data.cloudinary.CloudinaryService
import com.example.data.cloudinary.CloudinaryUploadResult
import com.example.data.model.AppNotification
import com.example.data.model.MissingPerson
import com.example.data.model.PotentialMatch
import com.example.data.model.Sighting
import com.example.data.repository.MatchRepository
import com.example.data.repository.NotificationRepository
import com.example.data.repository.SightingRepository
import com.example.utils.NotificationUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SightingUiState {
    object Idle : SightingUiState()
    object ProcessingFace : SightingUiState()
    data class FaceDetected(val result: FaceDetectionResult) : SightingUiState()
    object Submitting : SightingUiState()
    data class Success(val sighting: Sighting, val matchesFound: List<PotentialMatch>) : SightingUiState()
    data class Error(val message: String) : SightingUiState()
}

class SightingViewModel(
    private val sightingRepository: SightingRepository = SightingRepository(),
    private val matchRepository: MatchRepository = MatchRepository(),
    private val notificationRepository: NotificationRepository = NotificationRepository(),
    private val faceEngine: FaceRecognitionEngine = FaceRecognitionEngine(),
    private val cloudinaryService: CloudinaryService = CloudinaryService()
) : ViewModel() {

    val sightings: StateFlow<List<Sighting>> = sightingRepository.sightings

    private val _uiState = MutableStateFlow<SightingUiState>(SightingUiState.Idle)
    val uiState: StateFlow<SightingUiState> = _uiState.asStateFlow()

    fun checkFace(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = SightingUiState.ProcessingFace
            val result = faceEngine.detectFace(bitmap)
            _uiState.value = SightingUiState.FaceDetected(result)
        }
    }

    fun submitSighting(
        context: Context,
        description: String,
        latitude: Double,
        longitude: Double,
        locationName: String,
        date: String,
        time: String,
        bitmap: Bitmap?,
        reporterId: String,
        reporterContact: String,
        allCases: List<MissingPerson>
    ) {
        viewModelScope.launch {
            _uiState.value = SightingUiState.Submitting

            var imageUrl = ""
            var embedding: List<Float> = emptyList()

            if (bitmap != null) {
                val faceResult = faceEngine.detectFace(bitmap)
                embedding = faceResult.embedding

                when (val uploadResult = cloudinaryService.uploadImage(bitmap)) {
                    is CloudinaryUploadResult.Success -> {
                        imageUrl = uploadResult.imageUrl
                    }
                    is CloudinaryUploadResult.Error -> {
                        imageUrl = ""
                    }
                }
            }

            val sightingId = "sight_${System.currentTimeMillis()}"

            // Run automated matching algorithm across all active cases
            val matchedList = matchRepository.findMatchesForEmbedding(
                sightingEmbedding = embedding,
                sightingImageUrl = imageUrl,
                sightingLocation = locationName,
                sightingDate = date,
                sightingId = sightingId,
                allCases = allCases
            )

            val topScore = matchedList.firstOrNull()?.similarityScore ?: 0
            val topMatchPerson = matchedList.firstOrNull()?.personName ?: ""

            val newSighting = Sighting(
                id = sightingId,
                missingPersonId = matchedList.firstOrNull()?.missingPersonId ?: "",
                imageUrl = imageUrl,
                description = description,
                latitude = latitude,
                longitude = longitude,
                locationName = locationName,
                date = date,
                time = time,
                reportedBy = reporterId,
                reporterContact = reporterContact,
                similarityScore = topScore,
                status = if (topScore >= 70) "POTENTIAL_MATCH_DETECTED" else "SUBMITTED"
            )

            sightingRepository.submitSighting(newSighting)

            // Trigger real-time Notification alert if match found
            if (topScore >= 70 && topMatchPerson.isNotEmpty()) {
                val notifTitle = "Potential Match Detected"
                val notifMsg = "Possible match found for $topMatchPerson — $topScore% similarity at $locationName."
                
                NotificationUtils.showMatchNotification(context, notifTitle, notifMsg)
                notificationRepository.addNotification(
                    AppNotification(
                        title = notifTitle,
                        message = notifMsg,
                        type = "MATCH",
                        targetCaseId = matchedList.first().missingPersonId
                    )
                )
            }

            _uiState.value = SightingUiState.Success(newSighting, matchedList)
        }
    }

    fun resetState() {
        _uiState.value = SightingUiState.Idle
    }
}
