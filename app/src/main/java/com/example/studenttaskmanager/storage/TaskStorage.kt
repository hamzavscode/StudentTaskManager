package com.example.studenttaskmanager.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.studenttaskmanager.model.Task
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class TaskStorage(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "task_prefs",
        Context.MODE_PRIVATE
    )
    private val gson = Gson()

    companion object {
        private const val KEY_TASKS = "tasks"
    }

    fun saveTasks(tasks: List<Task>) {
        val json = gson.toJson(tasks)
        prefs.edit().putString(KEY_TASKS, json).apply()
    }

    fun getTasks(): List<Task> {
        val json = prefs.getString(KEY_TASKS, null) ?: return emptyList()
        val type = object : TypeToken<List<Task>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addTask(task: Task) {
        val currentTasks = getTasks().toMutableList()
        currentTasks.add(task)
        saveTasks(currentTasks)
    }

    fun updateTask(task: Task) {
        val tasks = getTasks().toMutableList()
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index != -1) {
            tasks[index] = task
            saveTasks(tasks)
        }
    }

    fun deleteTask(taskId: String) {
        val tasks = getTasks().toMutableList()
        tasks.removeAll { it.id == taskId }
        saveTasks(tasks)
    }

    fun getTaskById(taskId: String): Task? {
        return getTasks().find { it.id == taskId }
    }

    fun clearOldTasks(currentTime: Long) {
        val tasks = getTasks().filter {
            it.dateTime > currentTime || !it.isDone
        }
        saveTasks(tasks)
    }
}