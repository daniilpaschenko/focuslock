package com.example.focuslock.domain.repository

/**
 * Provides access to the Android accessibility permission state needed by the
 * enforcement service
 */
interface AccessibilityPermissionRepository {
    fun isAccessibilityServiceEnabled(): Boolean
}
