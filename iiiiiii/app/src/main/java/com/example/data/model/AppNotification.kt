package com.example.data.model

data class AppNotification(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "MATCH", // MATCH, SIGHTING, STATUS_UPDATE, GEO_ALERT
    val targetCaseId: String = "",
    val isRead: Boolean = false
)
