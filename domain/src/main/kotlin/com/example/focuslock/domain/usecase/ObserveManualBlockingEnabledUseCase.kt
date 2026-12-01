package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.repository.ManualBlockingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveManualBlockingEnabledUseCase @Inject constructor(
    private val manualBlockingRepository: ManualBlockingRepository,
) {
    operator fun invoke(): Flow<Boolean> = manualBlockingRepository.observeEnabled()
}
