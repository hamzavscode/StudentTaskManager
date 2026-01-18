package com.example.studenttaskmanager.worker

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.studenttaskmanager.storage.TaskStorage
import com.example.studenttaskmanager.util.Constants

class CleanupWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        return try {
            val taskStorage = TaskStorage(applicationContext)
            val currentTime = System.currentTimeMillis()
           val thresholdTime = currentTime - (Constants.CLEANUP_DAYS_OLD * 24 * 60 * 60 * 1000L)

            val tasks = taskStorage.getTasks()
            val tasksBeforeCleanup = tasks.size

            val tasksToKeep = tasks.filter { task ->
                !task.isDone || task.dateTime > thresholdTime
            }

            taskStorage.saveTasks(tasksToKeep)

            val tasksDeleted = tasksBeforeCleanup - tasksToKeep.size
            Log.d("CleanupWorker", "$tasksDeleted tâche(s) ancienne(s) supprimée(s)")

            Result.success()
        } catch (e: Exception) {
            Log.e("CleanupWorker", "Erreur lors du nettoyage", e)
            Result.failure()
        }
    }
}