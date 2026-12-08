package com.example.focuslock.feature.focus

import androidx.lifecycle.SavedStateHandle
import com.example.focuslock.domain.model.App
import com.example.focuslock.domain.model.FocusPreset
import com.example.focuslock.domain.repository.AccessibilityPermissionRepository
import com.example.focuslock.domain.repository.BlockedAppsRepository
import com.example.focuslock.domain.repository.FocusPresetRepository
import com.example.focuslock.domain.repository.FocusSessionRepository
import com.example.focuslock.domain.repository.ManualBlockingRepository
import com.example.focuslock.domain.usecase.CreatePresetUseCase
import com.example.focuslock.domain.usecase.DeletePresetUseCase
import com.example.focuslock.domain.usecase.IsAccessibilityPermissionGrantedUseCase
import com.example.focuslock.domain.usecase.ObserveBlockedAppsUseCase
import com.example.focuslock.domain.usecase.ObserveManualBlockingEnabledUseCase
import com.example.focuslock.domain.usecase.ObservePresetsUseCase
import com.example.focuslock.domain.usecase.RenamePresetUseCase
import com.example.focuslock.domain.usecase.SetManualBlockingEnabledUseCase
import com.example.focuslock.domain.usecase.StartFocusSessionUseCase
import com.example.focuslock.domain.usecase.UpdatePresetDefaultDurationUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class FocusViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private val presetRepository: FocusPresetRepository = mock()
    private val manualBlockingRepository: ManualBlockingRepository = mock()
    private val blockedAppsRepository: BlockedAppsRepository = mock()
    private val focusSessionRepository: FocusSessionRepository = mock()
    private val accessibilityPermissionRepository: AccessibilityPermissionRepository = mock()

    private val preset = FocusPreset(
        id = "preset-1",
        name = "Work",
        defaultDurationMinutes = 25,
        blockedApps = listOf(App("com.example.app", "App")),
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        whenever(manualBlockingRepository.observeEnabled()).thenReturn(flowOf(false))
        whenever(blockedAppsRepository.observeBlockedApps()).thenReturn(flowOf(emptyList()))
        whenever(presetRepository.observePresets()).thenReturn(flowOf(listOf(preset)))
        whenever(accessibilityPermissionRepository.isAccessibilityServiceEnabled()).thenReturn(true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun kotlinx.coroutines.test.TestScope.collectUiState(viewModel: FocusViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

    @Test
    fun `delete selected preset clears selection`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.onPresetSelected(preset.id)
        advanceUntilIdle()
        viewModel.deletePreset(preset.id)
        advanceUntilIdle()

        verify(presetRepository).deletePreset(preset.id)
        assertNull(viewModel.uiState.value.selectedPresetId)
    }

    @Test
    fun `update selected preset default duration updates timer`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.onPresetSelected(preset.id)
        advanceUntilIdle()
        viewModel.updatePresetDefaultDuration(preset.id, 45)
        advanceUntilIdle()

        verify(presetRepository).updatePresetDefaultDuration(preset.id, 45)
        assertEquals(45, viewModel.uiState.value.selectedMinutes)
    }

    @Test
    fun `rename preset calls repository`() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        collectUiState(viewModel)
        advanceUntilIdle()

        viewModel.renamePreset(preset.id, "Deep Work")
        advanceUntilIdle()

        verify(presetRepository).renamePreset(preset.id, "Deep Work")
    }

    private fun createViewModel(
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
    ): FocusViewModel = FocusViewModel(
        savedStateHandle = savedStateHandle,
        observePresets = ObservePresetsUseCase(presetRepository),
        observeManualBlockingEnabled = ObserveManualBlockingEnabledUseCase(manualBlockingRepository),
        observeBlockedApps = ObserveBlockedAppsUseCase(blockedAppsRepository),
        createPresetUseCase = CreatePresetUseCase(presetRepository),
        renamePresetUseCase = RenamePresetUseCase(presetRepository),
        deletePresetUseCase = DeletePresetUseCase(presetRepository),
        updatePresetDefaultDurationUseCase = UpdatePresetDefaultDurationUseCase(presetRepository),
        startFocusSessionUseCase = StartFocusSessionUseCase(focusSessionRepository),
        setManualBlockingEnabledUseCase = SetManualBlockingEnabledUseCase(manualBlockingRepository),
        isAccessibilityPermissionGranted = IsAccessibilityPermissionGrantedUseCase(accessibilityPermissionRepository),
    )
}
