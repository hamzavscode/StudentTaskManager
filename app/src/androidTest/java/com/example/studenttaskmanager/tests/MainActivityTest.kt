package com.example.studenttaskmanager.tests

import android.Manifest
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intended
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import com.example.studenttaskmanager.R
import com.example.studenttaskmanager.ui.AddTaskActivity
import com.example.studenttaskmanager.ui.MainActivity
import com.example.studenttaskmanager.ui.NotificationHistoryActivity
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @get:Rule
    val permissionRule: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.POST_NOTIFICATIONS
    )

    @Before
    fun setUp() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun testUIElementsVisibility() {
        onView(withId(R.id.tvCustomTitle)).check(matches(isDisplayed()))
        onView(withId(R.id.searchContainer)).check(matches(isDisplayed()))
        onView(withId(R.id.fabAdd)).check(matches(isDisplayed()))
    }

    @Test
    fun testAddNewTaskFlow() {
        onView(withId(R.id.fabAdd)).perform(click())

        val taskTitle = "Test Task Espresso"
        onView(withId(R.id.titleInput)).perform(typeText(taskTitle), closeSoftKeyboard())
        onView(withId(R.id.descriptionInput)).perform(typeText("Description test"), closeSoftKeyboard())

        onView(withId(R.id.saveButton)).perform(click())

        onView(withText(taskTitle)).check(matches(isDisplayed()))
    }

    @Test
    fun testSearchInput() {
        val searchText = "Test"
        onView(withId(R.id.searchInput))
            .perform(replaceText(searchText), closeSoftKeyboard())

        onView(withId(R.id.searchInput)).check(matches(withText(searchText)))
    }

    @Test
    fun testFilterButtons() {
        onView(withId(R.id.btnPending)).perform(click())
        onView(withId(R.id.btnDone)).perform(click())
        onView(withId(R.id.btnAll)).perform(click())
    }

    @Test
    fun testOpenNotifications() {
        Thread.sleep(1000)
        onView(withId(R.id.action_notifications)).perform(click())
        intended(hasComponent(NotificationHistoryActivity::class.java.name))
    }
}