package com.example.studenttaskmanager.storage

import android.content.Context
import com.example.studenttaskmanager.model.NotificationHistoryItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class NotificationStorage(context: Context) {
    private val prefs = context.getSharedPreferences("notification_history", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveNotification(item: NotificationHistoryItem) {
        val history = getHistory().toMutableList()
        history.add(0, item)
        
        val limitedHistory = if (history.size > 50) history.take(50) else history
        
        prefs.edit().putString("history_list", gson.toJson(limitedHistory)).apply()
    }

    fun getHistory(): List<NotificationHistoryItem> {
        val json = prefs.getString("history_list", null) ?: return emptyList()
        val type = object : TypeToken<List<NotificationHistoryItem>>() {}.type
        return gson.fromJson(json, type)
    }

    fun clearHistory() {
        prefs.edit().remove("history_list").apply()
    }
}
