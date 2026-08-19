package com.example.data.model

enum class CaseStatus(val label: String, val stepIndex: Int) {
    REPORTED("Reported", 0),
    UNDER_INVESTIGATION("Under Investigation", 1),
    POTENTIAL_MATCH("Potential Match", 2),
    VERIFIED("Verified", 3),
    RESOLVED("Resolved", 4)
}

data class MissingPerson(
    val id: String = "",
    val name: String = "",
    val age: Int = 0,
    val gender: String = "Unknown",
    val description: String = "",
    val lastKnownLocation: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val dateLastSeen: String = "",
    val contactNumber: String = "",
    val imageUrl: String = "",
    val faceEmbedding: List<Float> = emptyList(),
    val status: CaseStatus = CaseStatus.REPORTED,
    val reportedBy: String = "",
    val reporterName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
