package com.example.springvalidation

import com.example.springvalidation.domain.DraftState
import com.example.springvalidation.domain.DraftStorage
import com.example.springvalidation.presentation.interaction.NewNoteUiAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class NewNoteViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialState_isEmptyByDefault() = runTest {
        val viewModel =
            _root_ide_package_.com.example.springvalidation.presentation.screens.NewNoteViewModel(
                FakeDraftStorage()
            )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("", state.title)
        assertEquals("", state.description)
        assertFalse(state.keepDraft)
    }

    @Test
    fun draft_isNotRestored_whenKeepDraftIsOff() = runTest {
        val storage = FakeDraftStorage()

        val originalViewModel =
            _root_ide_package_.com.example.springvalidation.presentation.screens.NewNoteViewModel(
                storage
            )
        advanceUntilIdle()

        originalViewModel.onAction(NewNoteUiAction.TitleChanged("My Note Title"))
        originalViewModel.onAction(NewNoteUiAction.DescriptionChanged("My Note Description"))
        originalViewModel.onAction(NewNoteUiAction.KeepDraftChanged(false))
        advanceUntilIdle()

        val recreatedViewModel =
            _root_ide_package_.com.example.springvalidation.presentation.screens.NewNoteViewModel(
                storage
            )
        advanceUntilIdle()

        val restoredState = recreatedViewModel.uiState.value
        assertFalse(restoredState.keepDraft)
        assertEquals("", restoredState.title)
        assertEquals("", restoredState.description)
    }

    @Test
    fun draft_isRestored_whenKeepDraftIsOn() = runTest {
        val storage = FakeDraftStorage()

        val originalViewModel =
            _root_ide_package_.com.example.springvalidation.presentation.screens.NewNoteViewModel(
                storage
            )
        advanceUntilIdle()

        originalViewModel.onAction(NewNoteUiAction.TitleChanged("My Note Title"))
        originalViewModel.onAction(NewNoteUiAction.DescriptionChanged("My Note Description"))
        originalViewModel.onAction(NewNoteUiAction.KeepDraftChanged(true))
        advanceUntilIdle()

        val recreatedViewModel =
            _root_ide_package_.com.example.springvalidation.presentation.screens.NewNoteViewModel(
                storage
            )
        advanceUntilIdle()

        val restoredState = recreatedViewModel.uiState.value
        assertTrue(restoredState.keepDraft)
        assertEquals("My Note Title", restoredState.title)
        assertEquals("My Note Description", restoredState.description)
    }

    @Test
    fun draft_isNotCleared_whenKeepDraftToggledOff() = runTest {
        val viewModel =
            _root_ide_package_.com.example.springvalidation.presentation.screens.NewNoteViewModel(
                FakeDraftStorage()
            )
        advanceUntilIdle()

        viewModel.onAction(NewNoteUiAction.TitleChanged("My Note Title"))
        viewModel.onAction(NewNoteUiAction.DescriptionChanged("My Note Description"))
        viewModel.onAction(NewNoteUiAction.KeepDraftChanged(true))
        advanceUntilIdle()

        viewModel.onAction(NewNoteUiAction.KeepDraftChanged(false))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("My Note Title", state.title)
        assertEquals("My Note Description", state.description)
        assertFalse(state.keepDraft)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = StandardTestDispatcher()
) : org.junit.rules.TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

private class FakeDraftStorage : DraftStorage {
    private val draftState = MutableStateFlow(DraftState())

    override val draftFlow: Flow<DraftState> = draftState.asStateFlow()

    override suspend fun saveDraft(title: String, description: String) {
        draftState.value = DraftState(
            title = title,
            description = description
        )
    }

    override suspend fun clearDraft() {
        draftState.value = DraftState()
    }
}