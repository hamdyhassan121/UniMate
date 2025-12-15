package com.example.unimate

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CourseUiTest {


    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun testAddCourseFlow() {

        onView(withId(R.id.fabAdd)).perform(click())

        onView(withId(R.id.etCourseNameInput))
            .perform(typeText("Espresso Test"), closeSoftKeyboard())

        onView(withId(R.id.etProfessorInput))
            .perform(typeText("Dr. Robot"), closeSoftKeyboard())

        onView(withText("Save")).perform(click())

        onView(withText("Espresso Test")).check(matches(isDisplayed()))
    }
}