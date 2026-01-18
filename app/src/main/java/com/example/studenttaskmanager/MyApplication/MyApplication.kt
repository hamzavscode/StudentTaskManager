package com.example.studenttaskmanager

import android.app.Application
import com.example.studenttaskmanager.notification.NotificationHelper

class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        NotificationHelper(this)
    }
}