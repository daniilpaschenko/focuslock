package com.example.focuslock.domain.usecase

import com.example.focuslock.domain.model.App
import com.example.focuslock.domain.model.FocusSession
import com.example.focuslock.domain.model.FocusSessionStatus
import com.example.focuslock.domain.repository.BlockedAppsRepository
import com.example.focuslock.domain.repository.FocusSessionRepository
import com.example.focuslock.domain.repository.ManualBlockingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class GetActiveBlockedPackagesUseCaseTest {

    private val chrome = App("com.android.chrome", "Chrome")
    private val youtube = App("com.google.android.youtube", "YouTube")

    @Test
    fun `manual mode uses global blocked apps`() = runTest {
        val useCase = createUseCase(
            manualEnabled = true,
            globalBlocked = listOf(chrome),
            activeSession = session(blockedApps = listOf(youtube)),
        )

        assertEquals(setOf(chrome.packageName), useCase())
    }

    @Test
    fun `focus mode uses active session apps`() = runTest {
        val useCase = createUseCase(
            manualEnabled = false,
            globalBlocked = listOf(chrome),
            activeSession = session(blockedApps = listOf(youtube)),
        )

        assertEquals(setOf(youtube.packageName), useCase())
    }

    @Test
    fun `focus mode returns empty set when no active session`() = runTest {
        val useCase = createUseCase(
            manualEnabled = false,
            globalBlocked = listOf(chrome),
            activeSession = null,
        )

        assertEquals(emptySet<String>(), useCase())
    }

    @Test
    fun `focus mode returns empty set when session time has elapsed`() = runTest {
        val expired = session(
            blockedApps = listOf(youtube),
            startedAt = Instant.now().minusSeconds(30 * 60.toLong()),
            plannedDurationMinutes = 5,
        )
        val useCase = createUseCase(
            manualEnabled = false,
            globalBlocked = listOf(chrome),
            activeSession = expired,
        )

        assertEquals(emptySet<String>(), useCase())
    }

    private fun createUseCase(
        manualEnabled: Boolean,
        globalBlocked: List<App>,
        activeSession: FocusSession?,
    ): GetActiveBlockedPackagesUseCase = GetActiveBlockedPackagesUseCase(
        manualBlockingRepository = FakeManualBlockingRepository(manualEnabled),
        blockedAppsRepository = FakeBlockedAppsRepository(globalBlocked),
        focusSessionRepository = FakeFocusSessionRepository(activeSession),
    )

    private fun session(
        blockedApps: List<App>,
        startedAt: Instant = Instant.now().minusSeconds(60),
        plannedDurationMinutes: Int = 25,
    ): FocusSession = FocusSession(
        id = "session-1",
        startedAt = startedAt,
        plannedDurationMinutes = plannedDurationMinutes,
        blockedApps = blockedApps,
        status = FocusSessionStatus.ACTIVE,
    )

    private class FakeManualBlockingRepository(
        private val enabled: Boolean,
    ) : ManualBlockingRepository {
        override fun observeEnabled(): Flow<Boolean> = flowOf(enabled)
        override suspend fun setEnabled(enabled: Boolean) = Unit
    }

    private class FakeBlockedAppsRepository(
        private val apps: List<App>,
    ) : BlockedAppsRepository {
        override fun observeBlockedApps(): Flow<List<App>> = flowOf(apps)
        override suspend fun addBlockedApp(app: App) = Unit
        override suspend fun removeBlockedApp(packageName: String) = Unit
        override suspend fun isAppBlocked(packageName: String): Boolean =
            apps.any { it.packageName == packageName }
    }

    private class FakeFocusSessionRepository(
        private val activeSession: FocusSession?,
    ) : FocusSessionRepository {
        override suspend fun getActiveSession(): FocusSession? = activeSession
        override suspend fun getSessions(): List<FocusSession> = listOfNotNull(activeSession)
        override suspend fun startSession(session: FocusSession) = Unit
        override suspend fun completeSession(sessionId: String, endedAt: Instant) = Unit
    }
}
