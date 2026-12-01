package com.example.focuslock.feature.focus

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.focuslock.domain.usecase.CreatePresetUseCase
import com.example.focuslock.domain.usecase.ObservePresetsUseCase
import com.example.focuslock.domain.usecase.StartFocusSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observePresets: ObservePresetsUseCase,
    private val createPresetUseCase: CreatePresetUseCase,
    private val startFocusSessionUseCase: StartFocusSessionUseCase,
) : ViewModel() {

    private val selectedMinutes = savedStateHandle.getStateFlow(
        KEY_SELECTED_MINUTES,
        FocusUiState.DEFAULT_DURATION_MINUTES,
    )
    private val selectedPresetId = savedStateHandle.getStateFlow<String?>(
        KEY_SELECTED_PRESET_ID,
        null,
    )
    private val presets = observePresets().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    // keeps 1 buffered event so snackbar messages aren't lost during UI recreation
    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    val uiState: StateFlow<FocusUiState> = combine(
        selectedMinutes,
        presets,
        selectedPresetId,
    ) { minutes, presetList, presetId ->
        FocusUiState(
            selectedMinutes = minutes,
            presets = presetList,
            selectedPresetId = presetId,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FocusUiState(),
    )

    fun onDecreaseDuration() {
        updateMinutes(uiState.value.selectedMinutes - FocusUiState.DURATION_STEP_MINUTES)
    }

    fun onIncreaseDuration() {
        updateMinutes(uiState.value.selectedMinutes + FocusUiState.DURATION_STEP_MINUTES)
    }

    fun onPresetSelected(presetId: String) {
        val preset = uiState.value.presets.firstOrNull { it.id == presetId } ?: return
        savedStateHandle[KEY_SELECTED_PRESET_ID] = presetId
        updateMinutes(preset.defaultDurationMinutes)
    }

    fun createPreset(name: String) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return
        viewModelScope.launch {
            val presetId = createPresetUseCase(
                name = trimmedName,
                defaultDurationMinutes = uiState.value.selectedMinutes,
            )
            savedStateHandle[KEY_SELECTED_PRESET_ID] = presetId
            _snackbarMessages.tryEmit(SNACKBAR_PRESET_CREATED)
            _navigateToPresetApps.tryEmit(presetId)
        }
    }

    private val _navigateToPresetApps = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val navigateToPresetApps = _navigateToPresetApps.asSharedFlow()

    fun onStartClicked() {
        val selectedPreset = uiState.value.selectedPreset
        if (selectedPreset == null) {
            _snackbarMessages.tryEmit(SNACKBAR_SELECT_PRESET)
            return
        }

        viewModelScope.launch {
            startFocusSessionUseCase(
                plannedDurationMinutes = uiState.value.selectedMinutes,
                blockedApps = selectedPreset.blockedApps,
            )
            _snackbarMessages.tryEmit(SNACKBAR_SESSION_STARTED)
        }
    }

    private fun updateMinutes(minutes: Int) {
        savedStateHandle[KEY_SELECTED_MINUTES] = minutes.coerceIn(
            FocusUiState.MIN_DURATION_MINUTES,
            FocusUiState.MAX_DURATION_MINUTES,
        )
    }

    private companion object {
        const val KEY_SELECTED_MINUTES = "focus_selected_minutes"
        const val KEY_SELECTED_PRESET_ID = "focus_selected_preset_id"
        const val SNACKBAR_SELECT_PRESET = "Select or create a preset to start"
        const val SNACKBAR_PRESET_CREATED = "Preset created"
        const val SNACKBAR_SESSION_STARTED = "Session started (screen in development)"
    }
}
