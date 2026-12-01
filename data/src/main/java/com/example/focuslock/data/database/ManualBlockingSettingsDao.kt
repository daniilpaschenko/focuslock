package com.example.focuslock.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ManualBlockingSettingsDao {

    @Query("SELECT isEnabled FROM manual_blocking_settings WHERE id = :id")
    fun observeEnabled(id: Int = ManualBlockingSettingsEntity.SINGLETON_ID): Flow<Boolean?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: ManualBlockingSettingsEntity)
}
