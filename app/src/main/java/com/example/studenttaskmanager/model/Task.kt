package com.example.studenttaskmanager.model

data class Task(
    val id: String,
    val title: String,
    val description: String,
    val dateTime: Long,
    val isDone: Boolean,
    val imagePath: String?
)