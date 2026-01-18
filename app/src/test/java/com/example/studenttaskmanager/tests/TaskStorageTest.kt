package com.example.studenttaskmanager.tests

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.studenttaskmanager.model.Task
import com.example.studenttaskmanager.storage.TaskStorage
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.*

@RunWith(AndroidJUnit4::class)
class TaskStorageTest {

    private lateinit var taskStorage: TaskStorage
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        taskStorage = TaskStorage(context)
        taskStorage.saveTasks(emptyList())
    }

    @After
    fun tearDown() {
        taskStorage.saveTasks(emptyList())
    }

    @Test
    fun testAddTask() {
        val task = createTestTask()

        taskStorage.addTask(task)
        val tasks = taskStorage.getTasks()

        assertEquals(1, tasks.size)
        assertEquals(task.id, tasks[0].id)
        assertEquals(task.title, tasks[0].title)
    }

    @Test
    fun testGetTasks() {
        val task1 = createTestTask(title = "Tâche 1")
        val task2 = createTestTask(title = "Tâche 2")

        taskStorage.addTask(task1)
        taskStorage.addTask(task2)

        val tasks = taskStorage.getTasks()
        assertEquals(2, tasks.size)
    }

    @Test
    fun testUpdateTask() {
        val task = createTestTask()
        taskStorage.addTask(task)

        val updatedTask = task.copy(
            title = "Titre modifié",
            isDone = true
        )
        taskStorage.updateTask(updatedTask)

        val tasks = taskStorage.getTasks()
        assertEquals(1, tasks.size)
        assertEquals("Titre modifié", tasks[0].title)
        assertTrue(tasks[0].isDone)
    }

    @Test
    fun testDeleteTask() {
        val task1 = createTestTask(title = "Tâche 1")
        val task2 = createTestTask(title = "Tâche 2")

        taskStorage.addTask(task1)
        taskStorage.addTask(task2)

        taskStorage.deleteTask(task1.id)

        val tasks = taskStorage.getTasks()
        assertEquals(1, tasks.size)
        assertEquals(task2.id, tasks[0].id)
    }

    @Test
    fun testGetTaskById() {
        val task = createTestTask()
        taskStorage.addTask(task)

        val retrievedTask = taskStorage.getTaskById(task.id)

        assertNotNull(retrievedTask)
        assertEquals(task.id, retrievedTask?.id)
        assertEquals(task.title, retrievedTask?.title)
    }

    @Test
    fun testGetTaskByIdNotFound() {
        val retrievedTask = taskStorage.getTaskById("non_existent_id")
        assertNull(retrievedTask)
    }

    @Test
    fun testClearOldTasks() {
        val currentTime = System.currentTimeMillis()
        val oldTime = currentTime - (31L * 24 * 60 * 60 * 1000) // 31 jours

        val oldTask = createTestTask(
            title = "Vieille tâche",
            dateTime = oldTime,
            isDone = true
        )
        val recentTask = createTestTask(
            title = "Tâche récente",
            dateTime = currentTime
        )

        taskStorage.addTask(oldTask)
        taskStorage.addTask(recentTask)

        taskStorage.clearOldTasks(currentTime)

        val tasks = taskStorage.getTasks()
        assertEquals(1, tasks.size)
        assertEquals(recentTask.id, tasks[0].id)
    }

    @Test
    fun testSaveAndLoadMultipleTasks() {
        val tasks = listOf(
            createTestTask(title = "Tâche 1"),
            createTestTask(title = "Tâche 2"),
            createTestTask(title = "Tâche 3")
        )

        taskStorage.saveTasks(tasks)
        val loadedTasks = taskStorage.getTasks()

        assertEquals(tasks.size, loadedTasks.size)
        assertEquals(tasks[0].title, loadedTasks[0].title)
        assertEquals(tasks[1].title, loadedTasks[1].title)
        assertEquals(tasks[2].title, loadedTasks[2].title)
    }

    private fun createTestTask(
        title: String = "Test Task",
        description: String = "Test Description",
        dateTime: Long = System.currentTimeMillis(),
        isDone: Boolean = false,
        imagePath: String? = null
    ): Task {
        return Task(
            id = UUID.randomUUID().toString(),
            title = title,
            description = description,
            dateTime = dateTime,
            isDone = isDone,
            imagePath = imagePath
        )
    }
}