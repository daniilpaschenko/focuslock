package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.repository.FocusPresetRepository
import javax.inject.Inject

class RenamePresetUseCase @Inject constructor(
    private val focusPresetRepository: FocusPresetRepository,
) {
    suspend operator fun invoke(presetId: String, name: String) {
        focusPresetRepository.renamePreset(presetId, name.trim())
    }
}
