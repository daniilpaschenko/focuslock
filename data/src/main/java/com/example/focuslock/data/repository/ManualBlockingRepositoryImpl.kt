package com.example.focuslock.data.repository

import com.example.focuslock.data.database.ManualBlockingSettingsDao
import com.example.focuslock.data.database.ManualBlockingSettingsEntity
import com.example.focuslock.domain.repository.ManualBlockingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ManualBlockingRepositoryImpl @Inject constructor(
    private val manualBlockingSettingsDao: ManualBlockingSettingsDao,
) : ManualBlockingRepository {

    override fun observeEnabled(): Flow<Boolean> =
        manualBlockingSettingsDao.observeEnabled().map { it ?: false }

    override suspend fun setEnabled(enabled: Boolean) {
        manualBlockingSettingsDao.upsert(
            ManualBlockingSettingsEntity(isEnabled = enabled),
        )
    }
}
