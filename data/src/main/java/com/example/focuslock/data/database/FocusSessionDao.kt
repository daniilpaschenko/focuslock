package com.example.focuslock.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
interface FocusSessionDao {

    @Transaction
    @Query(
        "SELECT * FROM focus_sessions WHERE status = :activeStatus AND endedAtEpochMillis IS NULL ORDER BY startedAtEpochMillis DESC LIMIT 1"
    )
    suspend fun getActiveSessionWithApps(activeStatus: String = "ACTIVE"): FocusSessionWithApps?

    @Transaction
    @Query("SELECT * FROM focus_sessions ORDER BY startedAtEpochMillis DESC")
    suspend fun getSessionsWithApps(): List<FocusSessionWithApps>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionBlockedApps(apps: List<FocusSessionBlockedAppEntity>)

    @Transaction
    suspend fun startSession(session: FocusSessionEntity, apps: List<FocusSessionBlockedAppEntity>) {
        insertSession(session)
        if (apps.isNotEmpty()) {
            insertSessionBlockedApps(apps)
        }
    }

    @Query(
        "UPDATE focus_sessions SET endedAtEpochMillis = :endedAtEpochMillis, status = :status WHERE id = :sessionId"
    )
    suspend fun completeSession(sessionId: String, endedAtEpochMillis: Long, status: String)
}
