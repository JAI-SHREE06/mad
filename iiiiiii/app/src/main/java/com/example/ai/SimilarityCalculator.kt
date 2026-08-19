package com.example.ai

import com.example.data.model.MatchLevel
import com.example.utils.AppConfig
import kotlin.math.sqrt

object SimilarityCalculator {

    fun getMatchLevel(similarityScore: Int): MatchLevel {
        return when {
            similarityScore >= AppConfig.HIGH_MATCH_THRESHOLD -> MatchLevel.HIGH
            similarityScore >= AppConfig.POSSIBLE_MATCH_THRESHOLD -> MatchLevel.POSSIBLE
            else -> MatchLevel.LOW
        }
    }

    /**
     * Computes cosine similarity between two float vectors and maps it to a 0..100 percentage.
     */
    fun computeCosineSimilarity(vecA: List<Float>, vecB: List<Float>): Int {
        if (vecA.isEmpty() || vecB.isEmpty() || vecA.size != vecB.size) {
            return 0
        }

        var dotProduct = 0.0
        var normA = 0.0
        var normB = 0.0

        for (i in vecA.indices) {
            dotProduct += (vecA[i] * vecB[i]).toDouble()
            normA += (vecA[i] * vecA[i]).toDouble()
            normB += (vecB[i] * vecB[i]).toDouble()
        }

        if (normA == 0.0 || normB == 0.0) return 0

        val cosine = dotProduct / (sqrt(normA) * sqrt(normB))
        // Map [-1, 1] cosine to [0, 100]%
        val score = (((cosine + 1.0) / 2.0) * 100.0).toInt().coerceIn(0, 100)
        return score
    }
}
