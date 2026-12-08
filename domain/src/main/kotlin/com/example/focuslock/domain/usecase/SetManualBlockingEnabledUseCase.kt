package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.repository.ManualBlockingRepository
import javax.inject.Inject

class SetManualBlockingEnabledUseCase @Inject constructor(
    private val manualBlockingRepository: ManualBlockingRepository,
) {
    suspend operator fun invoke(enabled: Boolean) {
        manualBlockingRepository.setEnabled(enabled)
    }
}
