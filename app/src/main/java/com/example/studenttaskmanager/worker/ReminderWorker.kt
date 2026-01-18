package com.example.studenttaskmanager.worker

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.studenttaskmanager.notification.NotificationHelper
import com.example.studenttaskmanager.storage.TaskStorage
import com.example.studenttaskmanager.util.Constants

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val taskStorage = TaskStorage(applicationContext)
        val notificationHelper = NotificationHelper(applicationContext)

        val currentTime = System.currentTimeMillis()
        val tasks = taskStorage.getTasks()

        tasks.forEach { task ->
            if (!task.isDone) {
                val timeUntilTask = task.dateTime - currentTime

                if (timeUntilTask in 0..Constants.REMINDER_ADVANCE_TIME) {
                    notificationHelper.sendTaskReminder(task)
                }
            }
        }

        return Result.success()
    }
}