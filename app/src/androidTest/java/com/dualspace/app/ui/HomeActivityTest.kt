package com.dualspace.app.ui

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dualspace.app.R
import com.dualspace.app.presentation.ui.home.HomeActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(HomeActivity::class.java)

    @Test
    fun testHomeActivityDisplays() {
        // Check if key elements are displayed
        onView(withId(R.id.cardDeviceInfo))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.recyclerViewApps))
            .check(matches(isDisplayed()))
        
        onView(withId(R.id.cardAddDualApp))
            .check(matches(isDisplayed()))
    }

    @Test
    fun testAddDualAppButtonClick() {
        // Click on Add Dual App card
        onView(withId(R.id.cardAddDualApp))
            .perform(click())
        
        // Should navigate to App Selection (verify by checking if activity changes)
        // Note: This is a basic test - full navigation testing requires more setup
    }
}
