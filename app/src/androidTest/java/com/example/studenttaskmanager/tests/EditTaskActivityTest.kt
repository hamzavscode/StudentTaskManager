package com.example.studenttaskmanager.tests

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.model.Task
import com.example.studenttaskmanager.storage.TaskStorage
import com.example.studenttaskmanager.ui.EditTaskActivity
import com.example.studenttaskmanager.util.Constants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.*

@RunWith(AndroidJUnit4::class)
class EditTaskActivityTest {

    private lateinit var taskStorage: TaskStorage
    private lateinit var testTask: Task
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun setUp() {
        taskStorage = TaskStorage(context)
        
        testTask = Task(
            id = UUID.randomUUID().toString(),
            title = "Tâche Initiale",
            description = "Description à modifier",
            dateTime = System.currentTimeMillis(),
            isDone = false,
            imagePath = null
        )
        taskStorage.addTask(testTask)
    }

    @Test
    fun testTaskLoadingAndEdit() {
        val intent = Intent(context, EditTaskActivity::class.java).apply {
            putExtra(Constants.EXTRA_TASK_ID, testTask.id)
        }

        ActivityScenario.launch<EditTaskActivity>(intent).use {
            onView(withId(R.id.titleInput)).check(matches(withText("Tâche Initiale")))
            
            val updatedTitle = "Titre Modifié"
            onView(withId(R.id.titleInput)).perform(replaceText(updatedTitle), closeSoftKeyboard())
            
            onView(withId(R.id.updateButton)).perform(click())

            val taskInStorage = taskStorage.getTaskById(testTask.id)
            assertEquals(updatedTitle, taskInStorage?.title)
        }
    }

    @Test
    fun testDeleteTaskFlow() {
        val intent = Intent(context, EditTaskActivity::class.java).apply {
            putExtra(Constants.EXTRA_TASK_ID, testTask.id)
        }

        ActivityScenario.launch<EditTaskActivity>(intent).use {
            onView(withId(R.id.deleteButton)).perform(click())

            onView(withText("Supprimer")).perform(click())

            val deletedTask = taskStorage.getTaskById(testTask.id)
            assertNull(deletedTask)
        }
    }
}
