package com.example.springvalidation

import com.example.springvalidation.presentation.NewChapterViewModel
import com.example.springvalidation.presentation.interaction.NewChapterUiAction
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewChapterViewModelTest {

    @Test
    fun beginButton_disabled_whenTitleIsEmpty() {
        val viewModel = NewChapterViewModel()

        viewModel.onAction(NewChapterUiAction.OnChapterTitleChange("    "))
        viewModel.onAction(NewChapterUiAction.OnConfidenceLevelChange(5f))
        viewModel.onAction(NewChapterUiAction.OnReadinessCheckboxChange(true))

        val state = viewModel.uiState.value
        assertFalse(state.isBeginButtonEnabled)
    }

    @Test
    fun beginButton_disabled_whenConfidenceBelowThreshold() {
        val viewModel = NewChapterViewModel()

        viewModel.onAction(NewChapterUiAction.OnChapterTitleChange("Chapter 1"))
        viewModel.onAction(NewChapterUiAction.OnConfidenceLevelChange(3f))
        viewModel.onAction(NewChapterUiAction.OnReadinessCheckboxChange(true))

        val state = viewModel.uiState.value
        assertFalse(state.isBeginButtonEnabled)
    }

    @Test
    fun beginButton_enabled_whenConfidenceAtThreshold() {
        val viewModel = NewChapterViewModel()

        viewModel.onAction(NewChapterUiAction.OnChapterTitleChange("Chapter 1"))
        viewModel.onAction(NewChapterUiAction.OnConfidenceLevelChange(4f))
        viewModel.onAction(NewChapterUiAction.OnReadinessCheckboxChange(true))

        val state = viewModel.uiState.value
        assertTrue(state.isBeginButtonEnabled)
    }

    @Test
    fun beginButton_disabled_whenCheckboxIsUnchecked() {
        val viewModel = NewChapterViewModel()

        viewModel.onAction(NewChapterUiAction.OnChapterTitleChange("Chapter 1"))
        viewModel.onAction(NewChapterUiAction.OnConfidenceLevelChange(5f))
        viewModel.onAction(NewChapterUiAction.OnReadinessCheckboxChange(false))

        val state = viewModel.uiState.value
        assertFalse(state.isBeginButtonEnabled)
    }

    @Test
    fun beginButton_enabled_whenAllInputsAreValid() {
        val viewModel = NewChapterViewModel()

        viewModel.onAction(NewChapterUiAction.OnChapterTitleChange("Chapter 1"))
        viewModel.onAction(NewChapterUiAction.OnConfidenceLevelChange(5f))
        viewModel.onAction(NewChapterUiAction.OnReadinessCheckboxChange(true))

        val state = viewModel.uiState.value
        assertTrue(state.isBeginButtonEnabled)
    }
}