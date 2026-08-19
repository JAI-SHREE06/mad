package com.example.ai

import com.example.data.model.MissingPerson
import kotlin.math.abs

data class DuplicateCheckResult(
    val isDuplicateDetected: Boolean,
    val similarityScore: Int,
    val existingCase: MissingPerson? = null,
    val matchedFactors: List<String> = emptyList()
)

class DuplicateDetectionEngine(
    private val faceEngine: FaceRecognitionEngine = FaceRecognitionEngine()
) {

    fun checkForDuplicate(
        name: String,
        age: Int,
        gender: String,
        embedding: List<Float>,
        existingCases: List<MissingPerson>
    ): DuplicateCheckResult {
        if (existingCases.isEmpty()) {
            return DuplicateCheckResult(isDuplicateDetected = false, similarityScore = 0)
        }

        var maxSimilarity = 0
        var duplicateCase: MissingPerson? = null
        var bestFactors = mutableListOf<String>()

        for (case in existingCases) {
            var caseScore = 0
            val factors = mutableListOf<String>()

            // 1. Name comparison (Levenshtein distance similarity)
            val nameSim = calculateNameSimilarity(name.trim().lowercase(), case.name.trim().lowercase())
            if (nameSim >= 80) {
                caseScore += (nameSim * 0.40).toInt()
                factors.add("High name similarity (${nameSim}%)")
            } else if (nameSim >= 60) {
                caseScore += (nameSim * 0.25).toInt()
                factors.add("Partial name match")
            }

            // 2. Age proximity
            val ageDiff = abs(age - case.age)
            if (ageDiff == 0) {
                caseScore += 20
                factors.add("Exact age match (${age} yrs)")
            } else if (ageDiff <= 2) {
                caseScore += 12
                factors.add("Close age range (±${ageDiff} yrs)")
            }

            // 3. Gender matching
            if (gender.equals(case.gender, ignoreCase = true)) {
                caseScore += 10
            }

            // 4. Face embedding similarity
            if (embedding.isNotEmpty() && case.faceEmbedding.isNotEmpty()) {
                val faceSim = faceEngine.calculateSimilarity(embedding, case.faceEmbedding)
                if (faceSim >= 75) {
                    caseScore += (faceSim * 0.40).toInt()
                    factors.add("High facial match (${faceSim}%)")
                } else if (faceSim >= 60) {
                    caseScore += (faceSim * 0.20).toInt()
                }
            }

            val finalScore = caseScore.coerceIn(0, 100)
            if (finalScore > maxSimilarity) {
                maxSimilarity = finalScore
                duplicateCase = case
                bestFactors = factors
            }
        }

        val isDuplicate = maxSimilarity >= 70
        return DuplicateCheckResult(
            isDuplicateDetected = isDuplicate,
            similarityScore = maxSimilarity,
            existingCase = if (isDuplicate) duplicateCase else null,
            matchedFactors = bestFactors
        )
    }

    private fun calculateNameSimilarity(s1: String, s2: String): Int {
        if (s1 == s2) return 100
        if (s1.isEmpty() || s2.isEmpty()) return 0
        if (s1.contains(s2) || s2.contains(s1)) return 85

        val dp = Array(s1.length + 1) { IntArray(s2.length + 1) }
        for (i in 0..s1.length) dp[i][0] = i
        for (j in 0..s2.length) dp[0][j] = j

        for (i in 1..s1.length) {
            for (j in 1..s2.length) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }

        val distance = dp[s1.length][s2.length]
        val maxLen = maxOf(s1.length, s2.length)
        return (((maxLen - distance).toDouble() / maxLen.toDouble()) * 100).toInt().coerceIn(0, 100)
    }
}
