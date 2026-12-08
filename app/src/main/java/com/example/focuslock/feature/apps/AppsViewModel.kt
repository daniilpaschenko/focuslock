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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppsViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getInstalledApps: GetInstalledAppsUseCase,
    private val observeBlockedApps: ObserveBlockedAppsUseCase,
    private val blockedAppsRepository: BlockedAppsRepository,
    private val observePreset: ObservePresetUseCase,
    private val updatePresetApps: UpdatePresetAppsUseCase,
) : ViewModel() {

    val mode: AppsMode = savedStateHandle.get<String>(ARG_PRESET_ID)
        ?.let { AppsMode.Preset(it) }
        ?: AppsMode.Manual

    // null = still loading
    private val installedApps = MutableStateFlow<Result<List<App>>?>(null)

    // null = initial blocked apps not loaded yet
    private val draftBlockedApps = MutableStateFlow<List<App>?>(null)

    private val searchQuery: StateFlow<String> =
        savedStateHandle.getStateFlow(KEY_QUERY, "")

    val uiState: StateFlow<AppsUiState> = combine(
        installedApps,
        draftBlockedApps,
        searchQuery,
    ) { installedResult, draftBlocked, query ->
        when {
            installedResult == null || draftBlocked == null -> AppsUiState.Loading
            installedResult.isFailure -> AppsUiState.Error
            else -> {
                val installed = installedResult.getOrThrow()
                if (installed.isEmpty()) {
                    AppsUiState.Empty
                } else {
                    val blockedPackages = draftBlocked.mapTo(HashSet()) { it.packageName }
                    val (blockedApps, others) = installed.partition { it.packageName in blockedPackages }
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
        loadInitialBlockedApps()
    }

    fun onQueryChanged(query: String) {
        savedStateHandle[KEY_QUERY] = query
    }

    fun onAppSelectionChanged(app: App, blocked: Boolean) {
        val current = draftBlockedApps.value ?: return
        draftBlockedApps.value = if (blocked) {
            (current + app).distinctBy { it.packageName }
        } else {
            current.filterNot { it.packageName == app.packageName }
        }
    }

    fun onRetry() {
        installedApps.value = null
        loadInstalledApps()
        if (draftBlockedApps.value == null) {
            loadInitialBlockedApps()
        }
    }

    fun onDone(onComplete: () -> Unit) {
        val draft = draftBlockedApps.value ?: return
        viewModelScope.launch {
            saveBlockedApps(draft)
            onComplete()
        }
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            installedApps.value = runCatching { getInstalledApps() }
        }
    }

    private fun loadInitialBlockedApps() {
        viewModelScope.launch {
            draftBlockedApps.value = when (val m = mode) {
                AppsMode.Manual -> observeBlockedApps().first()
                is AppsMode.Preset -> observePreset(m.presetId).first()?.blockedApps.orEmpty()
            }
        }
    }

    private suspend fun saveBlockedApps(apps: List<App>) {
        when (val m = mode) {
            AppsMode.Manual -> {
                val original = observeBlockedApps().first()
                val originalPackages = original.mapTo(HashSet()) { it.packageName }
                val draftPackages = apps.mapTo(HashSet()) { it.packageName }

                apps.filter { it.packageName !in originalPackages }
                    .forEach { blockedAppsRepository.addBlockedApp(it) }
                original.filter { it.packageName !in draftPackages }
                    .forEach { blockedAppsRepository.removeBlockedApp(it.packageName) }
            }

            is AppsMode.Preset -> updatePresetApps(m.presetId, apps)
        }
    }

    companion object {
        const val ARG_PRESET_ID = "presetId"
        private const val KEY_QUERY = "query"
    }
}
