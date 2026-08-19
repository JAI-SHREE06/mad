package com.example.data.model

enum class MatchLevel(val label: String) {
    HIGH("HIGH MATCH"),
    POSSIBLE("POSSIBLE MATCH"),
    LOW("LOW MATCH")
}

data class PotentialMatch(
    val id: String = "",
    val missingPersonId: String = "",
    val sightingId: String = "",
    val personName: String = "",
    val personAge: Int = 0,
    val personImageUrl: String = "",
    val sightingImageUrl: String = "",
    val location: String = "",
    val similarityScore: Int = 0,
    val matchLevel: MatchLevel = MatchLevel.POSSIBLE,
    val date: String = "",
    val status: String = "PENDING_VERIFICATION",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
