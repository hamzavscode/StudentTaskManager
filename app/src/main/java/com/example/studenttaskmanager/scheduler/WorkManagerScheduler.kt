package com.example.studenttaskmanager.scheduler

import android.content.Context
import android.util.Log
import androidx.work.*
import com.example.studenttaskmanager.util.Constants
import com.example.studenttaskmanager.worker.CleanupWorker
import com.example.studenttaskmanager.worker.ReminderWorker
import com.example.studenttaskmanager.worker.SyncWorker
import java.util.*
import java.util.concurrent.TimeUnit

class WorkManagerScheduler(private val context: Context) {

    private val workManager = WorkManager.getInstance(context)
    private val TAG = "WorkManagerScheduler"

    fun scheduleAllWorkers() {
        scheduleReminderWorker()
        scheduleNightReviewWorker()
        scheduleCleanupWorker()
    }

    private fun scheduleReminderWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val reminderWork = PeriodicWorkRequestBuilder<ReminderWorker>(
            15, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .addTag(Constants.REMINDER_WORK_TAG)
            .build()

        workManager.enqueueUniquePeriodicWork(
            Constants.REMINDER_WORK_TAG,
            ExistingPeriodicWorkPolicy.KEEP,
            reminderWork
        )
    }

    private fun scheduleNightReviewWorker() {
        val currentDate = Calendar.getInstance()
        val dueDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 22)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }

        if (dueDate.before(currentDate)) {
            dueDate.add(Calendar.HOUR_OF_DAY, 24)
        }

        val initialDelay = dueDate.timeInMillis - currentDate.timeInMillis

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresBatteryNotLow(true)
            .build()

        val nightReviewWork = PeriodicWorkRequestBuilder<SyncWorker>(
            24, TimeUnit.HOURS
        )
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setConstraints(constraints)
            .addTag(Constants.SYNC_WORK_TAG)
            .build()

        workManager.enqueueUniquePeriodicWork(
            Constants.SYNC_WORK_TAG,
            ExistingPeriodicWorkPolicy.REPLACE,
            nightReviewWork
        )
    }

    private fun scheduleCleanupWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val cleanupWork = PeriodicWorkRequestBuilder<CleanupWorker>(
           7, TimeUnit.DAYS
        )
            .setConstraints(constraints)
            .addTag(Constants.CLEANUP_WORK_TAG)
            .build()

        workManager.enqueueUniquePeriodicWork(
            Constants.CLEANUP_WORK_TAG,
            ExistingPeriodicWorkPolicy.KEEP,
            cleanupWork
        )
    }








    fun cancelAllWorkers() {
        workManager.cancelAllWork()
    }
}
