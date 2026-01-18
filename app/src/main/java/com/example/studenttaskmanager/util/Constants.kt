package com.example.studenttaskmanager.util

object Constants {
    // Intent extras
    const val EXTRA_TASK_ID = "task_id"

    // Notification
    const val NOTIFICATION_CHANNEL_ID = "task_reminders"
    const val NOTIFICATION_CHANNEL_NAME = "Task Reminders"

    // WorkManager tags
    const val REMINDER_WORK_TAG = "reminder_work"
    const val SYNC_WORK_TAG = "sync_work"
    const val CLEANUP_WORK_TAG = "cleanup_work"

    // Request codes
    const val REQUEST_CODE_CAMERA = 100
    const val REQUEST_CODE_GALLERY = 104
    const val REQUEST_CODE_PERMISSIONS = 101

    // Permission Request codes
    const val RC_ALL_PERMISSIONS = 103
    const val RC_CAMERA_ONLY = 101
    const val RC_NOTIFICATIONS_ONLY = 102
    const val RC_CAMERA_AND_NOTIFICATIONS = 100
    const val RC_GALLERY_ONLY = 105

    // Time constants
    const val REMINDER_ADVANCE_TIME = 15 * 60 * 1000L // 15 minutes avant
    const val CLEANUP_DAYS_OLD = 7 // Supprimer les tâches > 7 jours
}