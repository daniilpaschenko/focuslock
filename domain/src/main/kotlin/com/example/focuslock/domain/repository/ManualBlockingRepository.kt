package com.example.focuslock.domain.repository

import kotlinx.coroutines.flow.Flow

interface ManualBlockingRepository {
    fun observeEnabled(): Flow<Boolean>
    suspend fun setEnabled(enabled: Boolean)
}
