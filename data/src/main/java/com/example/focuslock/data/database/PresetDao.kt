package com.example.focuslock.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * Access to focus presets and their blocked apps
 */
@Dao
interface PresetDao {

    // does all or none
    @Transaction
    @Query("SELECT * FROM focus_presets")
    fun observePresetsWithApps(): Flow<List<PresetWithApps>>

    @Transaction
    @Query("SELECT * FROM focus_presets WHERE id = :presetId")
    fun observePresetWithApps(presetId: String): Flow<PresetWithApps?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: PresetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPresetApps(apps: List<PresetBlockedAppEntity>)

    @Query("UPDATE focus_presets SET name = :name WHERE id = :presetId")
    suspend fun renamePreset(presetId: String, name: String)

    @Query("UPDATE focus_presets SET defaultDurationMinutes = :defaultDurationMinutes WHERE id = :presetId")
    suspend fun updatePresetDefaultDuration(presetId: String, defaultDurationMinutes: Int)

    @Query("DELETE FROM focus_presets WHERE id = :presetId")
    suspend fun deletePreset(presetId: String)

    @Query("DELETE FROM preset_blocked_apps WHERE presetId = :presetId")
    suspend fun deletePresetApps(presetId: String)

    @Transaction
    suspend fun replacePresetApps(presetId: String, apps: List<PresetBlockedAppEntity>) {
        deletePresetApps(presetId)
        if (apps.isNotEmpty()) {
            insertPresetApps(apps)
        }
    }
}
