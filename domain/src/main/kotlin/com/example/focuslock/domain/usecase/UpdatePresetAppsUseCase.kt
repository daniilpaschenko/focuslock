package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.model.App
import com.example.focuslock.domain.repository.FocusPresetRepository
import javax.inject.Inject

/**
 * Updates the blocked apps for a focus preset.
 */
class UpdatePresetAppsUseCase @Inject constructor(
    private val focusPresetRepository: FocusPresetRepository,
) {
    suspend operator fun invoke(presetId: String, apps: List<App>) {
        focusPresetRepository.updatePresetApps(presetId, apps)
    }
}
