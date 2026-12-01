package com.example.focuslock.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey
    val id: String,
    val startedAtEpochMillis: Long,
    val plannedDurationMinutes: Int,
    val endedAtEpochMillis: Long?,
    val status: String,
)
