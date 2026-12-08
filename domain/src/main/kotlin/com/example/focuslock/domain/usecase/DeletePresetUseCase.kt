package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.repository.FocusPresetRepository
import javax.inject.Inject

class DeletePresetUseCase @Inject constructor(
    private val focusPresetRepository: FocusPresetRepository,
) {
    suspend operator fun invoke(presetId: String) {
        focusPresetRepository.deletePreset(presetId)
    }
}
