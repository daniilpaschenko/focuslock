package com.example.focuslock.data.repository

import com.example.focuslock.data.database.FocusSessionBlockedAppEntity
import com.example.focuslock.data.database.FocusSessionDao
import com.example.focuslock.data.database.FocusSessionEntity
import com.example.focuslock.data.database.FocusSessionWithApps
import com.example.focuslock.domain.model.App
import com.example.focuslock.domain.model.FocusSession
import com.example.focuslock.domain.model.FocusSessionStatus
import com.example.focuslock.domain.repository.FocusSessionRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusSessionRepositoryImpl @Inject constructor(
    private val focusSessionDao: FocusSessionDao,
) : FocusSessionRepository {

    override suspend fun getActiveSession(): FocusSession? =
        focusSessionDao.getActiveSessionWithApps()?.toDomain()

    override suspend fun getSessions(): List<FocusSession> =
        focusSessionDao.getSessionsWithApps().map { it.toDomain() }

    override suspend fun startSession(session: FocusSession) {
        focusSessionDao.startSession(
            session = session.toEntity(),
            apps = session.blockedApps.map { app ->
                FocusSessionBlockedAppEntity(
                    sessionId = session.id,
                    packageName = app.packageName,
                    appName = app.appName,
                )
            },
        )
    }

    override suspend fun completeSession(sessionId: String, endedAt: Instant) {
        focusSessionDao.completeSession(
            sessionId = sessionId,
            endedAtEpochMillis = endedAt.toEpochMilli(),
            status = FocusSessionStatus.COMPLETED.name,
        )
    }

    private fun FocusSessionWithApps.toDomain(): FocusSession =
        FocusSession(
            id = session.id,
            startedAt = Instant.ofEpochMilli(session.startedAtEpochMillis),
            plannedDurationMinutes = session.plannedDurationMinutes,
            endedAt = session.endedAtEpochMillis?.let(Instant::ofEpochMilli),
            blockedApps = blockedApps.map { app ->
                App(
                    packageName = app.packageName,
                    appName = app.appName,
                )
            },
            status = FocusSessionStatus.valueOf(session.status),
        )

    private fun FocusSession.toEntity(): FocusSessionEntity =
        FocusSessionEntity(
            id = id,
            startedAtEpochMillis = startedAt.toEpochMilli(),
            plannedDurationMinutes = plannedDurationMinutes,
            endedAtEpochMillis = endedAt?.toEpochMilli(),
            status = status.name,
        )
}
