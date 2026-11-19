package com.example.focuslock.domain.model

/**
 * A reusable preset for focus sessions: name, default duration, and apps to block
 */
data class FocusPreset(
    val id: String,
    val name: String,
    val defaultDurationMinutes: Int,
    val blockedApps: List<App> = emptyList(),
)
