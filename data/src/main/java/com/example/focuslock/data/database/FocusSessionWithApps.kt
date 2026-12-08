package com.example.focuslock.data.database

import androidx.room.Embedded
import androidx.room.Relation

data class FocusSessionWithApps(
    @Embedded
    val session: FocusSessionEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionId",
    )
    val blockedApps: List<FocusSessionBlockedAppEntity>,
)
