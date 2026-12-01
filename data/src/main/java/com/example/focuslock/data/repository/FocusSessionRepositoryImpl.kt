package com.example.focuslock.data.repository

import com.example.focuslock.domain.model.FocusSession
import com.example.focuslock.domain.model.FocusSessionStatus
import com.example.focuslock.domain.repository.FocusSessionRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusSessionRepositoryImpl @Inject constructor() : FocusSessionRepository {

    private val sessions = mutableListOf<FocusSession>()

    override fun getActiveSession(): FocusSession? = synchronized(sessions) {
        sessions.firstOrNull { it.isOngoing }
    }

    override fun getSessions(): List<FocusSession> = synchronized(sessions) {
        sessions.toList()
    }

    override fun startSession(session: FocusSession) {
        synchronized(sessions) {
            sessions.add(session)
        }
    }

    override fun completeSession(sessionId: String, endedAt: Instant) {
        synchronized(sessions) {
            val index = sessions.indexOfFirst { it.id == sessionId }
            if (index >= 0) {
                val session = sessions[index]
                sessions[index] = session.copy(
                    endedAt = endedAt,
                    status = FocusSessionStatus.COMPLETED,
                )
            }
        }
    }
}
