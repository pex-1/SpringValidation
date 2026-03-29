package com.example.springvalidation

import android.net.Uri
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.springvalidation.presentation.NewChapterScreen
import com.example.springvalidation.presentation.interaction.FirstMomentUiState
import com.example.springvalidation.presentation.permission.CameraPermissionState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NewChapterScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun initialState_rendersPromptAndButton() {
        val captureText = context.getString(R.string.capture_text)
        val takeSpringPhoto = context.getString(R.string.take_spring_photo)
        val firstSpringMoment = context.getString(R.string.first_spring_moment)
        val capturedPhotoTitle = context.getString(R.string.captured_photo_title)
        val updateMoment = context.getString(R.string.update_moment)
        val cameraPermissionTitle = context.getString(R.string.camera_permission_title)
        val openSettings = context.getString(R.string.open_settings)
        val cancel = context.getString(R.string.cancel)

        composeRule.setContent {
            MaterialTheme {
                NewChapterScreen(
                    uiState = FirstMomentUiState(
                        screenState = FirstMomentUiState.ScreenState.Initial,
                        permission = CameraPermissionState.Unknown,
                        showPermissionExplanationDialog = false
                    ),
                    onAction = {}
                )
            }
        }

        composeRule.waitForIdle()

        composeRule.onNodeWithText(captureText).assertIsDisplayed()
        composeRule.onNodeWithText(takeSpringPhoto).assertIsDisplayed()

        composeRule.onNodeWithText(firstSpringMoment).assertDoesNotExist()
        composeRule.onNodeWithText(capturedPhotoTitle).assertDoesNotExist()
        composeRule.onNodeWithText(updateMoment).assertDoesNotExist()

        composeRule.onNodeWithText(cameraPermissionTitle).assertDoesNotExist()
        composeRule.onNodeWithText(openSettings).assertDoesNotExist()
        composeRule.onNodeWithText(cancel).assertDoesNotExist()
    }

    @Test
    fun capturedState_rendersSuccessUI() {
        val captureText = context.getString(R.string.capture_text)
        val takeSpringPhoto = context.getString(R.string.take_spring_photo)
        val firstSpringMoment = context.getString(R.string.first_spring_moment)
        val capturedPhotoTitle = context.getString(R.string.captured_photo_title)
        val updateMoment = context.getString(R.string.update_moment)

        composeRule.setContent {
            MaterialTheme {
                NewChapterScreen(
                    uiState = FirstMomentUiState(
                        screenState = FirstMomentUiState.ScreenState.Captured(
                            Uri.parse("content://test/photo")
                        ),
                        permission = CameraPermissionState.Granted,
                        showPermissionExplanationDialog = false
                    ),
                    onAction = {}
                )
            }
        }

        composeRule.waitForIdle()

        composeRule.onNodeWithText(firstSpringMoment).assertIsDisplayed()
        composeRule.onNodeWithText(capturedPhotoTitle).assertIsDisplayed()
        composeRule.onNodeWithText(updateMoment).assertIsDisplayed()

        composeRule.onNodeWithText(captureText).assertDoesNotExist()
        composeRule.onNodeWithText(takeSpringPhoto).assertDoesNotExist()
    }

    @Test
    fun permissionDialog_rendersWhenShown() {
        val cameraPermissionTitle = context.getString(R.string.camera_permission_title)
        val openSettings = context.getString(R.string.open_settings)
        val cancel = context.getString(R.string.cancel)

        composeRule.setContent {
            MaterialTheme {
                NewChapterScreen(
                    uiState = FirstMomentUiState(
                        screenState = FirstMomentUiState.ScreenState.Initial,
                        permission = CameraPermissionState.PermanentlyDenied,
                        showPermissionExplanationDialog = true
                    ),
                    onAction = {}
                )
            }
        }

        composeRule.waitForIdle()

        composeRule.onNodeWithText(cameraPermissionTitle).assertIsDisplayed()
        composeRule.onNodeWithText(openSettings).assertIsDisplayed()
        composeRule.onNodeWithText(cancel).assertIsDisplayed()
    }
}