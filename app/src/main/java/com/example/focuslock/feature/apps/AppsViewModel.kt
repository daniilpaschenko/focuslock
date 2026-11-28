package com.example.focuslock.feature.apps

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.focuslock.domain.model.App
import com.example.focuslock.domain.repository.BlockedAppsRepository
import com.example.focuslock.domain.usecase.GetInstalledAppsUseCase
import com.example.focuslock.domain.usecase.ObserveBlockedAppsUseCase
import com.example.focuslock.domain.usecase.ObservePresetUseCase
import com.example.focuslock.domain.usecase.UpdatePresetAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppsViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getInstalledApps: GetInstalledAppsUseCase,
    observeBlockedApps: ObserveBlockedAppsUseCase,
    private val blockedAppsRepository: BlockedAppsRepository,
    observePreset: ObservePresetUseCase,
    private val updatePresetApps: UpdatePresetAppsUseCase,
) : ViewModel() {

    val mode: AppsMode = savedStateHandle.get<String>(ARG_PRESET_ID)
        ?.let { AppsMode.Preset(it) }
        ?: AppsMode.Manual

    // null = still loading
    private val installedApps = MutableStateFlow<Result<List<App>>?>(null)

    private val searchQuery: StateFlow<String> =
        savedStateHandle.getStateFlow(KEY_QUERY, "")

    private val blockedApps: Flow<List<App>> = when (val m = mode) {
        AppsMode.Manual -> observeBlockedApps()
        is AppsMode.Preset -> observePreset(m.presetId).map { it?.blockedApps.orEmpty() }
    }

    private val blockedPackages: Flow<Set<String>> = blockedApps.map { apps ->
        apps.mapTo(HashSet()) { it.packageName }
    }

    private val blockedAppsState: StateFlow<List<App>> = blockedApps.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = emptyList(),
    )

    val uiState: StateFlow<AppsUiState> = combine(
        installedApps,
        blockedPackages,
        searchQuery,
    ) { installedResult, blocked, query ->
        when {
            installedResult == null -> AppsUiState.Loading
            installedResult.isFailure -> AppsUiState.Error
            else -> {
                val installed = installedResult.getOrThrow()
                if (installed.isEmpty()) {
                    AppsUiState.Empty
                } else {
                    val (blockedApps, others) = installed.partition { it.packageName in blocked }
                    AppsUiState.Content(
                        blockedApps = blockedApps.sortedBy { it.appName.lowercase() },
                        allowedApps = others
                            .filter { it.appName.contains(query.trim(), ignoreCase = true) }
                            .sortedBy { it.appName.lowercase() },
                        searchQuery = query,
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppsUiState.Loading,
    )

    init {
        loadInstalledApps()
    }

    fun onQueryChanged(query: String) {
        savedStateHandle[KEY_QUERY] = query
    }

    fun onAppSelectionChanged(app: App, blocked: Boolean) {
        viewModelScope.launch {
            when (val m = mode) {
                AppsMode.Manual -> {
                    if (blocked) {
                        blockedAppsRepository.addBlockedApp(app)
                    } else {
                        blockedAppsRepository.removeBlockedApp(app.packageName)
                    }
                }

                is AppsMode.Preset -> {
                    val current = blockedAppsState.value
                    val updated = if (blocked) {
                        (current + app).distinctBy { it.packageName }
                    } else {
                        current.filterNot { it.packageName == app.packageName }
                    }
                    updatePresetApps(m.presetId, updated)
                }
            }
        }
    }

    fun onRetry() {
        installedApps.value = null
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            installedApps.value = runCatching { getInstalledApps() }
        }
    }

    companion object {
        const val ARG_PRESET_ID = "presetId"
        private const val KEY_QUERY = "query"
    }
}
