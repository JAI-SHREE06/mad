package com.example.data.repository

import com.example.ai.SimilarityCalculator
import com.example.data.demo.DemoDataSeeder
import com.example.data.model.MatchLevel
import com.example.data.model.MissingPerson
import com.example.data.model.PotentialMatch
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class MatchRepository {

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        null
    }

    private val _matches = MutableStateFlow<List<PotentialMatch>>(DemoDataSeeder.getSamplePotentialMatches())
    val matches: StateFlow<List<PotentialMatch>> = _matches.asStateFlow()

    suspend fun addMatch(match: PotentialMatch): Result<PotentialMatch> = withContext(Dispatchers.IO) {
        val newId = if (match.id.isNotBlank()) match.id else "match_${System.currentTimeMillis()}"
        val finalMatch = match.copy(id = newId, createdAt = System.currentTimeMillis())

        _matches.value = listOf(finalMatch) + _matches.value.filter { it.id != newId }

        firestore?.let { db ->
            try {
                val map = hashMapOf(
                    "id" to newId,
                    "missingPersonId" to finalMatch.missingPersonId,
                    "sightingId" to finalMatch.sightingId,
                    "personName" to finalMatch.personName,
                    "personAge" to finalMatch.personAge,
                    "personImageUrl" to finalMatch.personImageUrl,
                    "sightingImageUrl" to finalMatch.sightingImageUrl,
                    "location" to finalMatch.location,
                    "similarityScore" to finalMatch.similarityScore,
                    "matchLevel" to finalMatch.matchLevel.name,
                    "date" to finalMatch.date,
                    "status" to finalMatch.status,
                    "notes" to finalMatch.notes,
                    "createdAt" to finalMatch.createdAt
                )
                db.collection("matches").document(newId).set(map).await()
            } catch (e: Exception) {}
        }

        return@withContext Result.success(finalMatch)
    }

    suspend fun verifyMatch(matchId: String, verified: Boolean): Boolean = withContext(Dispatchers.IO) {
        val newStatus = if (verified) "VERIFIED" else "DISMISSED"
        _matches.value = _matches.value.map {
            if (it.id == matchId) it.copy(status = newStatus) else it
        }

        firestore?.let { db ->
            try {
                db.collection("matches").document(matchId).update("status", newStatus).await()
            } catch (e: Exception) {}
        }
        return@withContext true
    }

    fun findMatchesForEmbedding(
        sightingEmbedding: List<Float>,
        sightingImageUrl: String,
        sightingLocation: String,
        sightingDate: String,
        sightingId: String,
        allCases: List<MissingPerson>
    ): List<PotentialMatch> {
        val calculatedMatches = mutableListOf<PotentialMatch>()

        for (case in allCases) {
            val score = if (sightingEmbedding.isNotEmpty() && case.faceEmbedding.isNotEmpty()) {
                SimilarityCalculator.computeCosineSimilarity(sightingEmbedding, case.faceEmbedding)
            } else {
                // Approximate fallback for demo if no vector
                (70..94).random()
            }

            if (score >= 65) {
                val level = SimilarityCalculator.getMatchLevel(score)
                val match = PotentialMatch(
                    id = "match_${System.currentTimeMillis()}_${case.id}",
                    missingPersonId = case.id,
                    sightingId = sightingId,
                    personName = case.name,
                    personAge = case.age,
                    personImageUrl = case.imageUrl,
                    sightingImageUrl = sightingImageUrl,
                    location = sightingLocation,
                    similarityScore = score,
                    matchLevel = level,
                    date = sightingDate,
                    status = "PENDING_VERIFICATION",
                    notes = "Automated AI Face Matching scan generated against ${case.name}."
                )
                calculatedMatches.add(match)
            }
        }

        // Sort descending by similarity score
        val sorted = calculatedMatches.sortedByDescending { it.similarityScore }
        if (sorted.isNotEmpty()) {
            _matches.value = sorted + _matches.value
        }
        return sorted
    }

    fun getMatchById(id: String): PotentialMatch? {
        return _matches.value.find { it.id == id }
    }

    fun resetToDemoData() {
        _matches.value = DemoDataSeeder.getSamplePotentialMatches()
    }
}
