package com.example.data.repository

import com.example.data.demo.DemoDataSeeder
import com.example.data.model.CaseStatus
import com.example.data.model.MissingPerson
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class MissingPersonRepository {

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        null
    }

    private val _cases = MutableStateFlow<List<MissingPerson>>(emptyList())
    val cases: StateFlow<List<MissingPerson>> = _cases.asStateFlow()

    init {
        listenToFirestoreCases()
    }

    private fun listenToFirestoreCases() {
        firestore?.let { db ->
            try {
                db.collection("missingPersons")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            // Log error or handle failure
                            return@addSnapshotListener
                        }
                        
                        if (snapshot == null || snapshot.isEmpty) {
                            _cases.value = emptyList()
                            return@addSnapshotListener
                        }

                        val remoteCases = snapshot.documents.mapNotNull { doc ->
                            try {
                                val statusStr = doc.getString("status") ?: "REPORTED"
                                val status = try {
                                    CaseStatus.valueOf(statusStr)
                                } catch (e: Exception) {
                                    CaseStatus.REPORTED
                                }

                                @Suppress("UNCHECKED_CAST")
                                val embeddingList = (doc.get("faceEmbedding") as? List<Double>)?.map { it.toFloat() } ?: emptyList()

                                MissingPerson(
                                    id = doc.id,
                                    name = doc.getString("name") ?: "",
                                    age = (doc.getLong("age") ?: 0L).toInt(),
                                    gender = doc.getString("gender") ?: "Unknown",
                                    description = doc.getString("description") ?: "",
                                    lastKnownLocation = doc.getString("lastKnownLocation") ?: "",
                                    latitude = doc.getDouble("latitude") ?: 0.0,
                                    longitude = doc.getDouble("longitude") ?: 0.0,
                                    dateLastSeen = doc.getString("dateLastSeen") ?: "",
                                    contactNumber = doc.getString("contactNumber") ?: "",
                                    imageUrl = doc.getString("imageUrl") ?: "",
                                    faceEmbedding = embeddingList,
                                    status = status,
                                    reportedBy = doc.getString("reportedBy") ?: "",
                                    reporterName = doc.getString("reporterName") ?: "",
                                    createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                                    updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        _cases.value = remoteCases
                    }
            } catch (e: Exception) {}
        }
    }

    suspend fun addMissingPerson(person: MissingPerson): Result<MissingPerson> = withContext(Dispatchers.IO) {
        val newId = if (person.id.isNotBlank()) person.id else "case_${System.currentTimeMillis()}"
        val finalPerson = person.copy(id = newId, createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())

        // Attempt Firestore save
        firestore?.let { db ->
            try {
                val caseMap = hashMapOf(
                    "id" to newId,
                    "name" to finalPerson.name,
                    "age" to finalPerson.age,
                    "gender" to finalPerson.gender,
                    "description" to finalPerson.description,
                    "lastKnownLocation" to finalPerson.lastKnownLocation,
                    "latitude" to finalPerson.latitude,
                    "longitude" to finalPerson.longitude,
                    "dateLastSeen" to finalPerson.dateLastSeen,
                    "contactNumber" to finalPerson.contactNumber,
                    "imageUrl" to finalPerson.imageUrl,
                    "faceEmbedding" to finalPerson.faceEmbedding,
                    "status" to finalPerson.status.name,
                    "reportedBy" to finalPerson.reportedBy,
                    "reporterName" to finalPerson.reporterName,
                    "createdAt" to finalPerson.createdAt,
                    "updatedAt" to finalPerson.updatedAt
                )
                db.collection("missingPersons").document(newId).set(caseMap).await()
                return@withContext Result.success(finalPerson)
            } catch (e: Exception) {
                return@withContext Result.failure(e)
            }
        }

        return@withContext Result.failure(Exception("Firestore not initialized"))
    }

    suspend fun updateCaseStatus(caseId: String, newStatus: CaseStatus): Boolean = withContext(Dispatchers.IO) {
        _cases.value = _cases.value.map {
            if (it.id == caseId) it.copy(status = newStatus, updatedAt = System.currentTimeMillis()) else it
        }

        firestore?.let { db ->
            try {
                db.collection("missingPersons").document(caseId).update(
                    "status", newStatus.name,
                    "updatedAt", System.currentTimeMillis()
                ).await()
            } catch (e: Exception) {}
        }
        return@withContext true
    }

    fun getCaseById(id: String): MissingPerson? {
        return _cases.value.find { it.id == id }
    }

    fun resetToDemoData() {
        _cases.value = DemoDataSeeder.getSampleMissingPersons()
    }
}
