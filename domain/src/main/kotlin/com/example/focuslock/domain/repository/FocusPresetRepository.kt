package com.example.focuslock.domain.repository

import com.example.focuslock.domain.model.App
import com.example.focuslock.domain.model.FocusPreset
import kotlinx.coroutines.flow.Flow

/**
 * Repository for managing focus presets and their blocked apps
 */
interface FocusPresetRepository {

    fun observePresets(): Flow<List<FocusPreset>>

    fun observePreset(presetId: String): Flow<FocusPreset?>

    suspend fun createPreset(name: String, defaultDurationMinutes: Int): String

    suspend fun renamePreset(presetId: String, name: String)

    suspend fun updatePresetDefaultDuration(presetId: String, defaultDurationMinutes: Int)

    suspend fun deletePreset(presetId: String)

    suspend fun updatePresetApps(presetId: String, apps: List<App>)
}
