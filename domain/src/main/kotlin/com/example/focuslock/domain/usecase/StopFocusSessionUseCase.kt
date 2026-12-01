package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.repository.FocusSessionRepository
import java.time.Instant
import javax.inject.Inject

/**
 * Stops an active focus session
 */
class StopFocusSessionUseCase @Inject constructor(
    private val focusSessionRepository: FocusSessionRepository,
) {
    suspend operator fun invoke(sessionId: String, endedAt: Instant = Instant.now()) {
        focusSessionRepository.completeSession(sessionId = sessionId, endedAt = endedAt)
    }
}
