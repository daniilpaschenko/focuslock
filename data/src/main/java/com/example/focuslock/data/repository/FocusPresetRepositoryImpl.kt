package com.example.focuslock.data.repository

import com.example.focuslock.data.database.PresetBlockedAppEntity
import com.example.focuslock.data.database.PresetDao
import com.example.focuslock.data.database.PresetEntity
import com.example.focuslock.data.database.PresetWithApps
import com.example.focuslock.domain.model.App
import com.example.focuslock.domain.model.FocusPreset
import com.example.focuslock.domain.repository.FocusPresetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Stores and retrieves focus presets and their blocked apps
 */
@Singleton
class FocusPresetRepositoryImpl @Inject constructor(
    private val presetDao: PresetDao,
) : FocusPresetRepository {

    override fun observePresets(): Flow<List<FocusPreset>> =
        presetDao.observePresetsWithApps().map { presets ->
            presets.map { it.toDomain() }
        }

    override fun observePreset(presetId: String): Flow<FocusPreset?> =
        presetDao.observePresetWithApps(presetId).map { preset ->
            preset?.toDomain()
        }

    override suspend fun createPreset(name: String, defaultDurationMinutes: Int): String {
        // generates random unique key
        val presetId = UUID.randomUUID().toString()
        presetDao.insertPreset(
            PresetEntity(
                id = presetId,
                name = name,
                defaultDurationMinutes = defaultDurationMinutes,
            )
        )
        return presetId
    }

    override suspend fun renamePreset(presetId: String, name: String) {
        presetDao.renamePreset(presetId, name)
    }

    override suspend fun updatePresetDefaultDuration(presetId: String, defaultDurationMinutes: Int) {
        presetDao.updatePresetDefaultDuration(presetId, defaultDurationMinutes)
    }

    override suspend fun deletePreset(presetId: String) {
        presetDao.deletePreset(presetId)
    }

    override suspend fun updatePresetApps(presetId: String, apps: List<App>) {
        presetDao.replacePresetApps(
            presetId = presetId,
            apps = apps.map { app ->
                PresetBlockedAppEntity(
                    presetId = presetId,
                    packageName = app.packageName,
                    appName = app.appName,
                )
            },
        )
    }

    // extension to implement data -> domain transformation
    private fun PresetWithApps.toDomain(): FocusPreset =
        FocusPreset(
            id = preset.id,
            name = preset.name,
            defaultDurationMinutes = preset.defaultDurationMinutes,
            blockedApps = apps.map { app ->
                App(
                    packageName = app.packageName,
                    appName = app.appName,
                )
            },
        )
}
