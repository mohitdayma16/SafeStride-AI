package com.example.safestride_ai.model

data class EmergencyAlert(
    val userId: String = "guest",
    val name: String = "",
    val phone: String = "",
    val location: String = "",
    val note: String = "",
    val reason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

