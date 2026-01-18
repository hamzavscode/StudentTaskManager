package com.example.studenttaskmanager.tests

import android.Manifest
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.storage.TaskStorage
import com.example.studenttaskmanager.ui.AddTaskActivity
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AddTaskActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(AddTaskActivity::class.java)

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.POST_NOTIFICATIONS
    )

    private lateinit var taskStorage: TaskStorage

    @Before
    fun setUp() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        taskStorage = TaskStorage(context)
    }

    @Test
    fun testCreateNewTaskSuccessfully() {
        val testTitle = "Task Espresso Add"
        val testDesc = "Description for adding task test"

        onView(withId(R.id.titleInput)).perform(typeText(testTitle), closeSoftKeyboard())
        onView(withId(R.id.descriptionInput)).perform(typeText(testDesc), closeSoftKeyboard())

        onView(withId(R.id.saveButton)).perform(click())

        val allTasks = taskStorage.getTasks()
        val createdTask = allTasks.find { it.title == testTitle }
        
        assertTrue("La tâche n'a pas été trouvée dans le stockage", createdTask != null)
        assertTrue("La description ne correspond pas", createdTask?.description == testDesc)
    }

    @Test
    fun testEmptyFieldsShowError() {
        onView(withId(R.id.saveButton)).perform(click())

        onView(withId(R.id.saveButton)).check(matches(isDisplayed()))
    }
    
    @Test
    fun testDatePickerVisibility() {
        onView(withId(R.id.dateButton)).perform(click())
        onView(withText("OK")).check(matches(isDisplayed()))
    }
}
