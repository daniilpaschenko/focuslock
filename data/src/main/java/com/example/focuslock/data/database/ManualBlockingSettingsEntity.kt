package com.example.focuslock.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "manual_blocking_settings")
data class ManualBlockingSettingsEntity(
    @PrimaryKey
    val id: Int = SINGLETON_ID,
    val isEnabled: Boolean = false,
) {
    companion object {
        const val SINGLETON_ID = 0
    }
}
