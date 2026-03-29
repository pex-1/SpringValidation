package com.example.springvalidation

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.Lifecycle
import androidx.test.espresso.Espresso.pressBackUnconditionally
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.springvalidation.data.DataStoreAppStateRepository
import com.example.springvalidation.presentation.MainActivity
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NewMorningFlowTest {

    private val targetContext: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @get:Rule(order = 0)
    val clearStateRule = object : ExternalResource() {
        override fun before() {
            runBlocking {
                DataStoreAppStateRepository(targetContext).resetMorningState()
            }
        }
    }

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun waitForAppToBeReady() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.activityRule.scenario.state == Lifecycle.State.RESUMED
        }

        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.start_screen_button)
        ).assertIsDisplayed().assertIsEnabled()
    }

    @Test
    fun startScreen_isDisplayed_onAppLaunch() {
        waitForAppToBeReady()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.start_screen_title)
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.start_screen_prompt)
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.start_screen_button)
        ).assertIsDisplayed().assertIsEnabled()
    }

    @Test
    fun navigatesToFreshStartScreen_afterReset() {
        waitForAppToBeReady()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.start_screen_button)
        ).performClick()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.new_morning_headline)
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.new_morning_subheadline)
        ).assertIsDisplayed()

        composeRule.onNodeWithContentDescription(
            targetContext.getString(R.string.new_morning_image_description)
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.new_morning_snackbar_message)
        ).assertIsDisplayed()
    }

    @Test
    fun backStack_isCleared_afterReset() {
        waitForAppToBeReady()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.start_screen_button)
        ).performClick()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.new_morning_headline)
        ).assertIsDisplayed()

        pressBackUnconditionally()
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.start_screen_title)
        ).assertDoesNotExist()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.new_morning_headline)
        ).assertDoesNotExist()
    }

    @Test
    fun snackbar_isNotShown_again_afterRecreation() {
        waitForAppToBeReady()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.start_screen_button)
        ).performClick()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.new_morning_snackbar_message)
        ).assertIsDisplayed()

        composeRule.activityRule.scenario.recreate()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.activityRule.scenario.state == Lifecycle.State.RESUMED
        }
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        composeRule.waitForIdle()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.new_morning_headline)
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.new_morning_subheadline)
        ).assertIsDisplayed()

        composeRule.onNodeWithText(
            targetContext.getString(R.string.new_morning_snackbar_message)
        ).assertDoesNotExist()
    }
}