package com.example.data.repository

import com.example.data.demo.DemoDataSeeder
import com.example.data.model.Sighting
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class SightingRepository {

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        null
    }

    private val _sightings = MutableStateFlow<List<Sighting>>(DemoDataSeeder.getSampleSightings())
    val sightings: StateFlow<List<Sighting>> = _sightings.asStateFlow()

    suspend fun submitSighting(sighting: Sighting): Result<Sighting> = withContext(Dispatchers.IO) {
        val newId = if (sighting.id.isNotBlank()) sighting.id else "sight_${System.currentTimeMillis()}"
        val finalSighting = sighting.copy(id = newId, createdAt = System.currentTimeMillis())

        _sightings.value = listOf(finalSighting) + _sightings.value.filter { it.id != newId }

        firestore?.let { db ->
            try {
                val map = hashMapOf(
                    "id" to newId,
                    "missingPersonId" to finalSighting.missingPersonId,
                    "imageUrl" to finalSighting.imageUrl,
                    "description" to finalSighting.description,
                    "latitude" to finalSighting.latitude,
                    "longitude" to finalSighting.longitude,
                    "locationName" to finalSighting.locationName,
                    "date" to finalSighting.date,
                    "time" to finalSighting.time,
                    "reportedBy" to finalSighting.reportedBy,
                    "reporterContact" to finalSighting.reporterContact,
                    "similarityScore" to finalSighting.similarityScore,
                    "status" to finalSighting.status,
                    "createdAt" to finalSighting.createdAt
                )
                db.collection("sightings").document(newId).set(map).await()
            } catch (e: Exception) {}
        }

        return@withContext Result.success(finalSighting)
    }

    fun getSightingsForCase(caseId: String): List<Sighting> {
        return _sightings.value.filter { it.missingPersonId == caseId }
    }

    fun resetToDemoData() {
        _sightings.value = DemoDataSeeder.getSampleSightings()
    }
}
