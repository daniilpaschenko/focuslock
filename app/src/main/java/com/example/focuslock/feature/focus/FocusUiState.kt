package com.example.focuslock.feature.focus

import com.example.focuslock.domain.model.FocusPreset

data class FocusUiState(
    val selectedMinutes: Int = DEFAULT_DURATION_MINUTES,
    val presets: List<FocusPreset> = emptyList(),
    val selectedPresetId: String? = null,
    val isManualBlockingEnabled: Boolean = false,
    val manualBlockedAppsCount: Int = 0,
    val isAccessibilityPermissionGranted: Boolean = false,
) {
    val selectedPreset: FocusPreset?
        get() = presets.firstOrNull { it.id == selectedPresetId }

    val showManualBlockingEmptyHint: Boolean
        get() = isManualBlockingEnabled && manualBlockedAppsCount == 0

    companion object {
        const val DEFAULT_DURATION_MINUTES = 25
        const val MIN_DURATION_MINUTES = 5
        const val MAX_DURATION_MINUTES = 180
        const val DURATION_STEP_MINUTES = 5
    }
}
