package com.example.focuslock.data.database

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Preset with its blocked apps
 */
data class PresetWithApps(
    @Embedded
    val preset: PresetEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "presetId",
    )
    val apps: List<PresetBlockedAppEntity>,
)
