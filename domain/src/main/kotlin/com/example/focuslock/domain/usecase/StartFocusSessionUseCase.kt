package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.model.App
import com.example.focuslock.domain.model.FocusSession
import com.example.focuslock.domain.repository.FocusSessionRepository
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * Starts a new focus session
 */
class StartFocusSessionUseCase @Inject constructor(
    private val focusSessionRepository: FocusSessionRepository,
) {
    suspend operator fun invoke(
        plannedDurationMinutes: Int,
        blockedApps: List<App>,
        id: String = UUID.randomUUID().toString(),
        startedAt: Instant = Instant.now(),
    ): FocusSession {
        val session = FocusSession(
            id = id,
            startedAt = startedAt,
            plannedDurationMinutes = plannedDurationMinutes,
            blockedApps = blockedApps,
        )
        focusSessionRepository.startSession(session)
        return session
    }
}
