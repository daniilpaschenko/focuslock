package com.example.focuslock.data.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Room representation of an app blocked by a focus preset
 */
@Entity(
    tableName = "preset_blocked_apps",
    // unique pair of keys
    primaryKeys = ["presetId", "packageName"],
    foreignKeys = [
        ForeignKey(
            // which table are we referencing
            entity = PresetEntity::class,
            parentColumns = ["id"],
            childColumns = ["presetId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["presetId"])],
)
data class PresetBlockedAppEntity(
    val presetId: String,
    val packageName: String,
    val appName: String,
)
