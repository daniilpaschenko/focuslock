package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.repository.BlockedAppsRepository
import com.example.focuslock.domain.repository.FocusSessionRepository
import com.example.focuslock.domain.repository.ManualBlockingRepository
import kotlinx.coroutines.flow.first
import java.time.Instant
import javax.inject.Inject

/**
 * Source of truth for MVP enforcement
 *
 * Manual blocking and timed focus sessions are mutually exclusive. When manual
 * mode is on, the global blocked apps list is active. When it is off, the
 * currently active session's apps are active until the planned end time
 */
class GetActiveBlockedPackagesUseCase @Inject constructor(
    private val manualBlockingRepository: ManualBlockingRepository,
    private val blockedAppsRepository: BlockedAppsRepository,
    private val focusSessionRepository: FocusSessionRepository,
) {
    suspend operator fun invoke(): Set<String> {
        if (manualBlockingRepository.observeEnabled().first()) {
            return blockedAppsRepository.observeBlockedApps().first()
                .mapTo(HashSet()) { it.packageName }
        }

        val session = focusSessionRepository.getActiveSession() ?: return emptySet()
        val endsAt = session.startedAt.plusSeconds(session.plannedDurationMinutes * 60L)
        if (!session.isOngoing || Instant.now() >= endsAt) {
            return emptySet()
        }

        return session.blockedApps.mapTo(HashSet()) { it.packageName }
    }
}
