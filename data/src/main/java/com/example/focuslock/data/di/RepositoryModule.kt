package com.example.focuslock.data.di

import com.example.focuslock.data.repository.AccessibilityPermissionRepositoryImpl
import com.example.focuslock.data.repository.BlockedAppsRepositoryImpl
import com.example.focuslock.data.repository.FocusPresetRepositoryImpl
import com.example.focuslock.data.repository.FocusSessionRepositoryImpl
import com.example.focuslock.data.repository.InstalledAppsRepositoryImpl
import com.example.focuslock.data.repository.ManualBlockingRepositoryImpl
import com.example.focuslock.domain.repository.AccessibilityPermissionRepository
import com.example.focuslock.domain.repository.BlockedAppsRepository
import com.example.focuslock.domain.repository.FocusPresetRepository
import com.example.focuslock.domain.repository.FocusSessionRepository
import com.example.focuslock.domain.repository.InstalledAppsRepository
import com.example.focuslock.domain.repository.ManualBlockingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module // "this class contains instructions for creating and providing dependencies"
@InstallIn(SingletonComponent::class) // "dependencies from this module are available at the app lvl"
abstract class RepositoryModule {

    /**
     * "When someone requests an InstalledAppsRepository,
     * Hilt should provide them with an InstalledAppsRepositoryImpl"
     */
    @Binds
    @Singleton
    abstract fun bindInstalledAppsRepository(
        impl: InstalledAppsRepositoryImpl,
    ): InstalledAppsRepository

    @Binds
    @Singleton
    abstract fun bindBlockedAppsRepository(
        impl: BlockedAppsRepositoryImpl,
    ): BlockedAppsRepository

    @Binds
    @Singleton
    abstract fun bindFocusPresetRepository(
        impl: FocusPresetRepositoryImpl,
    ): FocusPresetRepository

    @Binds
    @Singleton
    abstract fun bindFocusSessionRepository(
        impl: FocusSessionRepositoryImpl,
    ): FocusSessionRepository

    @Binds
    @Singleton
    abstract fun bindManualBlockingRepository(
        impl: ManualBlockingRepositoryImpl,
    ): ManualBlockingRepository

    @Binds
    @Singleton
    abstract fun bindAccessibilityPermissionRepository(
        impl: AccessibilityPermissionRepositoryImpl,
    ): AccessibilityPermissionRepository
}