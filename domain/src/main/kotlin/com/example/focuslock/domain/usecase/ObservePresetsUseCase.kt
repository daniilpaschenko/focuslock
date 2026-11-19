package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.model.FocusPreset
import com.example.focuslock.domain.repository.FocusPresetRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observes all focus presets
 */
class ObservePresetsUseCase @Inject constructor(
    private val focusPresetRepository: FocusPresetRepository,
) {
    operator fun invoke(): Flow<List<FocusPreset>> = focusPresetRepository.observePresets()
}
