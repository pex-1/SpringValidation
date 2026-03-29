package com.example.springvalidation

import android.net.Uri
import app.cash.turbine.test
import com.example.springvalidation.domain.CapturedPhotoStorage
import com.example.springvalidation.presentation.FirstMomentViewModel
import com.example.springvalidation.presentation.interaction.FirstMomentUiAction
import com.example.springvalidation.presentation.interaction.FirstMomentUiEvent
import com.example.springvalidation.presentation.interaction.FirstMomentUiState
import com.example.springvalidation.presentation.permission.CameraPermissionState
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FirstMomentViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialState_whenNoSavedPhoto() = runTest {
        val storage = FakeCapturedPhotoStorage(savedUri = null)

        val viewModel = FirstMomentViewModel(storage)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(FirstMomentUiState.ScreenState.Initial, state.screenState)
        assertEquals(CameraPermissionState.Unknown, state.permission)
        assertFalse(state.showPermissionExplanationDialog)
    }

    @Test
    fun initialState_doesNotRequestPermissionAutomatically() = runTest {
        val storage = FakeCapturedPhotoStorage(savedUri = null)
        val viewModel = FirstMomentViewModel(storage)

        viewModel.events.test {
            advanceUntilIdle()
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun stateRestoration_loadsSavedPhoto() = runTest {
        val savedUri: Uri = mockk(relaxed = true)
        val storage = FakeCapturedPhotoStorage(savedUri = savedUri)

        val viewModel = FirstMomentViewModel(storage)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.screenState is FirstMomentUiState.ScreenState.Captured)

        val captured = state.screenState as FirstMomentUiState.ScreenState.Captured
        assertSame(savedUri, captured.photo)
    }

    @Test
    fun primaryButton_withGrantedPermission_emitsCameraEvent() = runTest {
        val storage = FakeCapturedPhotoStorage()
        val viewModel = FirstMomentViewModel(storage)
        advanceUntilIdle()

        viewModel.onAction(
            FirstMomentUiAction.OnPermissionSynced(CameraPermissionState.Granted)
        )

        viewModel.events.test {
            viewModel.onAction(FirstMomentUiAction.OnPrimaryButtonClicked)

            assertEquals(FirstMomentUiEvent.OpenCamera, awaitItem())
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun primaryButton_withUnknownPermission_requestsPermission() = runTest {
        val storage = FakeCapturedPhotoStorage()
        val viewModel = FirstMomentViewModel(storage)
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.onAction(FirstMomentUiAction.OnPrimaryButtonClicked)

            assertEquals(FirstMomentUiEvent.RequestCameraPermission, awaitItem())
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun primaryButton_withPermanentDenial_showsDialog() = runTest {
        val storage = FakeCapturedPhotoStorage()
        val viewModel = FirstMomentViewModel(storage)
        advanceUntilIdle()

        viewModel.onAction(
            FirstMomentUiAction.OnPermissionSynced(CameraPermissionState.PermanentlyDenied)
        )
        viewModel.onAction(FirstMomentUiAction.OnPrimaryButtonClicked)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.showPermissionExplanationDialog)
    }

    @Test
    fun permissionGrantedResult_opensCamera() = runTest {
        val storage = FakeCapturedPhotoStorage()
        val viewModel = FirstMomentViewModel(storage)
        advanceUntilIdle()

        viewModel.events.test {
            viewModel.onAction(
                FirstMomentUiAction.OnPermissionResult(CameraPermissionState.Granted)
            )

            assertEquals(FirstMomentUiEvent.OpenCamera, awaitItem())
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun photoCaptured_savesToStorageAndUpdatesState() = runTest {
        val storage = FakeCapturedPhotoStorage()
        val viewModel = FirstMomentViewModel(storage)
        val uri: Uri = mockk(relaxed = true)

        advanceUntilIdle()

        viewModel.onAction(FirstMomentUiAction.OnPhotoCaptured(uri))
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.screenState is FirstMomentUiState.ScreenState.Captured)

        val captured = state.screenState as FirstMomentUiState.ScreenState.Captured
        assertSame(uri, captured.photo)
        assertSame(uri, storage.getSavedPhotoUri())
    }

    private class FakeCapturedPhotoStorage(
        private var savedUri: Uri? = null
    ) : CapturedPhotoStorage {

        override suspend fun getSavedPhotoUri(): Uri? = savedUri

        override suspend fun savePhotoUri(uri: Uri) {
            savedUri = uri
        }
    }
}