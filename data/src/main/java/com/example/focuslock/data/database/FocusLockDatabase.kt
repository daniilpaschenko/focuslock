package com.example.focuslock.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        BlockedAppEntity::class,
        PresetEntity::class,
        PresetBlockedAppEntity::class,
        FocusSessionEntity::class,
        FocusSessionBlockedAppEntity::class,
        ManualBlockingSettingsEntity::class,
    ],
    version = 4,
    exportSchema = false, // in JSON-file
)
abstract class FocusLockDatabase : RoomDatabase() {

    abstract fun blockedAppsDao(): BlockedAppsDao

    abstract fun presetDao(): PresetDao

    abstract fun focusSessionDao(): FocusSessionDao

    abstract fun manualBlockingSettingsDao(): ManualBlockingSettingsDao
}
