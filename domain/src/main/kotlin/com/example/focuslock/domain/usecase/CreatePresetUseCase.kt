package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.repository.FocusPresetRepository
import javax.inject.Inject

/**
 * Creates a new focus preset and returns its id.
 */
class CreatePresetUseCase @Inject constructor(
    private val focusPresetRepository: FocusPresetRepository,
) {
    suspend operator fun invoke(name: String, defaultDurationMinutes: Int): String =
        focusPresetRepository.createPreset(name, defaultDurationMinutes)
}
