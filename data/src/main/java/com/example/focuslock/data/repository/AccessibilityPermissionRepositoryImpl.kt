package com.example.focuslock.data.repository

import android.content.Context
import android.provider.Settings
import com.example.focuslock.domain.repository.AccessibilityPermissionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccessibilityPermissionRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : AccessibilityPermissionRepository {

    override fun isAccessibilityServiceEnabled(): Boolean {
        val expectedComponent =
            "${context.packageName}/com.example.focuslock.enforcement.FocusBlockingAccessibilityService"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ).orEmpty()

        return enabledServices
            .split(':')
            .any { it.equals(expectedComponent, ignoreCase = true) }
    }
}
