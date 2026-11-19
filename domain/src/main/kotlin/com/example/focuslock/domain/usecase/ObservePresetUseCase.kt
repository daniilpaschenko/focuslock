package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.model.FocusPreset
import com.example.focuslock.domain.repository.FocusPresetRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observes a single focus preset by id
 */
class ObservePresetUseCase @Inject constructor(
    private val focusPresetRepository: FocusPresetRepository,
) {
    operator fun invoke(presetId: String): Flow<FocusPreset?> =
        focusPresetRepository.observePreset(presetId)
}
