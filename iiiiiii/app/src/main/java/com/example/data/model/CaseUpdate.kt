package com.example.data.model

data class CaseUpdate(
    val id: String = "",
    val caseId: String = "",
    val title: String = "",
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val authorName: String = "Investigator",
    val status: CaseStatus = CaseStatus.REPORTED
)
