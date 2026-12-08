package com.example.focuslock.feature.apps

sealed interface AppsMode {
    data object Manual : AppsMode
    data class Preset(val presetId: String) : AppsMode
}
