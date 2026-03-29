package com.example.springvalidation.presentation.startup

import com.example.springvalidation.domain.AppStateRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppStartViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun startDestination_isStartScreen_whenNoStateSaved() = runTest {
        val repository = FakeAppStateRepository(hasStarted = false)

        val viewModel = AppStartViewModel(repository)
        advanceUntilIdle()

        assertEquals(
            AppStartViewModel.StartDestination.Start,
            viewModel.startDestination.value
        )
    }

    @Test
    fun startDestination_isFreshStartScreen_whenMorningAlreadyStarted() = runTest {
        val repository = FakeAppStateRepository(hasStarted = true)

        val viewModel = AppStartViewModel(repository)
        advanceUntilIdle()

        assertEquals(
            AppStartViewModel.StartDestination.FreshStart,
            viewModel.startDestination.value
        )
    }

    private class FakeAppStateRepository(
        hasStarted: Boolean
    ) : AppStateRepository {

        private val state = MutableStateFlow(hasStarted)

        override val hasStartedNewMorning: Flow<Boolean> = state

        override suspend fun setNewMorningStarted() {
            state.value = true
        }

        override suspend fun resetMorningState() {
            state.value = false
        }
    }
}