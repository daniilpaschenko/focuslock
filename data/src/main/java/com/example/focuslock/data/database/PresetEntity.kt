package com.example.focuslock.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room representation of a focus preset
 */
@Entity(tableName = "focus_presets")
data class PresetEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val defaultDurationMinutes: Int,
)
