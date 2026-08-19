package com.example.data.model

data class Sighting(
    val id: String = "",
    val missingPersonId: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val locationName: String = "",
    val date: String = "",
    val time: String = "",
    val reportedBy: String = "",
    val reporterContact: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val similarityScore: Int = 0,
    val status: String = "PENDING_REVIEW"
)
