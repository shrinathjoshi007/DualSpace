package com.dualspace.app.ui

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dualspace.app.R
import com.dualspace.app.presentation.ui.splash.SplashActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SplashActivityTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(SplashActivity::class.java)

    @Test
    fun testSplashScreenDisplays() {
        // Verify splash screen elements are displayed
        onView(withText("Dual Space"))
            .check(matches(isDisplayed()))
        
        onView(withText("Run multiple accounts of the same app"))
            .check(matches(isDisplayed()))
    }
}
