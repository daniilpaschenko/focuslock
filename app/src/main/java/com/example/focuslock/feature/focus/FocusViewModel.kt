package com.example.focuslock.feature.focus

import androidx.lifecycle.ViewModel
import com.example.focuslock.domain.usecase.CreatePresetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FocusViewModel @Inject constructor(
    private val createPresetUseCase: CreatePresetUseCase,
) : ViewModel() {

    suspend fun createPreset(defaultDurationMinutes: Int): String =
        createPresetUseCase(
            name = DEFAULT_PRESET_NAME,
            defaultDurationMinutes = defaultDurationMinutes,
        )

    private companion object {
        const val DEFAULT_PRESET_NAME = "New preset"
    }
}
