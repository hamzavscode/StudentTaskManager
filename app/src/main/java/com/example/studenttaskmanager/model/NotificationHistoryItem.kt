package com.example.studenttaskmanager.model

data class NotificationHistoryItem(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long,
    val type: String
)
