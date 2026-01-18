package com.example.studenttaskmanager.worker

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.studenttaskmanager.notification.NotificationHelper
import com.example.studenttaskmanager.storage.TaskStorage
import java.util.*

class SyncWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        return try {
            val taskStorage = TaskStorage(applicationContext)
            val notificationHelper = NotificationHelper(applicationContext)

            val allTasks = taskStorage.getTasks()

            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, 1)

            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val tomorrowStart = calendar.timeInMillis

            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            val tomorrowEnd = calendar.timeInMillis

            val tomorrowTasks = allTasks.filter {
                it.dateTime in tomorrowStart..tomorrowEnd && !it.isDone
            }

            if (tomorrowTasks.isNotEmpty()) {
                notificationHelper.sendNightReviewNotification(tomorrowTasks.size)
                Log.d("SyncWorker", "Notification de révision envoyée pour ${tomorrowTasks.size} tâches")
            } else {
                Log.d("SyncWorker", "Aucune tâche en attente pour demain, pas de notification")
            }

            Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Erreur dans SyncWorker lors de la révision du soir", e)
            Result.retry()
        }
    }
}