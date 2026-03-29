package com.example.springvalidation

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class SeasonScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun loadingState_isDisplayedCorrectly() {
        composeTestRule.onNodeWithText("Checking season status…").assertIsDisplayed()

        composeTestRule.onNode(isToggleable())
            .assertExists()
            .assertIsNotEnabled()

        composeTestRule.onNode(
            hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)
        ).assertExists().assertIsDisplayed()
    }

    @Test
    fun winterState_isDisplayedCorrectly() {
        waitForWinterState()

        composeTestRule.onNodeWithText("Waiting for spring").assertIsDisplayed()

        composeTestRule.onNode(isToggleable())
            .assertIsEnabled()
            .assertIsOff()

        composeTestRule.onAllNodes(
            hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)
        ).assertCountEquals(0)

        composeTestRule.onNodeWithContentDescription("Winter scene")
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun springState_isDisplayedCorrectly() {
        waitForWinterState()

        composeTestRule.onNode(isToggleable())
            .assertIsEnabled()
            .performClick()

        composeTestRule.onNodeWithText("Spring is here").assertIsDisplayed()

        composeTestRule.onNode(isToggleable())
            .assertIsOn()

        composeTestRule.onAllNodes(
            hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)
        ).assertCountEquals(0)

        composeTestRule.onNodeWithContentDescription("Spring scene")
            .assertExists()
            .assertIsDisplayed()
    }

    private fun waitForWinterState() {
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithText("Waiting for spring")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }
}