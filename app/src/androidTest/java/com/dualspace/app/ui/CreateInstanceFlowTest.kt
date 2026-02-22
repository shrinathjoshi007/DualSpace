package com.dualspace.app.ui

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dualspace.app.R
import com.dualspace.app.presentation.ui.appselection.AppSelectionActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CreateInstanceFlowTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(AppSelectionActivity::class.java)

    @Test
    fun testAppSelectionScreenDisplays() {
        // Wait for apps to load
        Thread.sleep(2000)
        
        // Check if RecyclerView is displayed
        onView(withId(R.id.recyclerViewApps))
            .check(matches(isDisplayed()))
        
        // Check if Create button is displayed
        onView(withId(R.id.buttonCreateDualApp))
            .check(matches(isDisplayed()))
    }
}
