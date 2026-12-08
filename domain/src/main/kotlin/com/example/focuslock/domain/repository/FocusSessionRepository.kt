package com.example.focuslock.domain.repository

import com.example.focuslock.domain.model.FocusSession
import java.time.Instant

/**
 * Repository for storing and retrieving focus sessions
 */
interface FocusSessionRepository {
    suspend fun getActiveSession(): FocusSession?

    suspend fun getSessions(): List<FocusSession>

    suspend fun startSession(session: FocusSession)

    suspend fun completeSession(sessionId: String, endedAt: Instant)
}
