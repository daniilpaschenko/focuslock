package com.example.focuslock.feature.focus

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.focuslock.R
import com.example.focuslock.domain.model.FocusPreset

@Composable
fun FocusRoute(
    onOpenPresetApps: (presetId: String) -> Unit,
    onOpenManualApps: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FocusViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshAccessibilityPermission()
    }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.navigateToPresetApps.collect { presetId ->
            onOpenPresetApps(presetId)
        }
    }

    FocusScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onDecreaseDuration = viewModel::onDecreaseDuration,
        onIncreaseDuration = viewModel::onIncreaseDuration,
        onPresetSelected = viewModel::onPresetSelected,
        onCreatePreset = viewModel::createPreset,
        onStartClick = viewModel::onStartClicked,
        onManualBlockingEnabledChanged = viewModel::onManualBlockingEnabledChanged,
        onOpenManualApps = onOpenManualApps,
        onRenamePreset = viewModel::renamePreset,
        onUpdatePresetDefaultDuration = viewModel::updatePresetDefaultDuration,
        onDeletePreset = viewModel::deletePreset,
        onEditPresetApps = viewModel::onEditPresetApps,
        onOpenAccessibilitySettings = {
            context.startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(
    uiState: FocusUiState,
    snackbarHostState: SnackbarHostState,
    onDecreaseDuration: () -> Unit,
    onIncreaseDuration: () -> Unit,
    onPresetSelected: (String) -> Unit,
    onCreatePreset: (String) -> Unit,
    onStartClick: () -> Unit,
    onManualBlockingEnabledChanged: (Boolean) -> Unit,
    onOpenManualApps: () -> Unit,
    onRenamePreset: (String, String) -> Unit,
    onUpdatePresetDefaultDuration: (String, Int) -> Unit,
    onDeletePreset: (String) -> Unit,
    onEditPresetApps: (String) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPresetDialog by rememberSaveable { mutableStateOf(false) }
    var showCreatePresetDialog by rememberSaveable { mutableStateOf(false) }
    var presetToEditId by rememberSaveable { mutableStateOf<String?>(null) }
    var presetToDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    val presetToEdit = presetToEditId?.let { id -> uiState.presets.firstOrNull { it.id == id } }
    val presetToDelete = presetToDeleteId?.let { id -> uiState.presets.firstOrNull { it.id == id } }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(text = stringResource(R.string.focus_title)) })
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            if (!uiState.isManualBlockingEnabled) {
                Text(
                    text = stringResource(R.string.focus_duration_label),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    IconButton(
                        onClick = onDecreaseDuration,
                        enabled = uiState.selectedMinutes > FocusUiState.MIN_DURATION_MINUTES,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = stringResource(R.string.focus_decrease_duration),
                        )
                    }

                    Text(
                        text = stringResource(R.string.focus_minutes_value, uiState.selectedMinutes),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.SemiBold,
                    )

                    IconButton(
                        onClick = onIncreaseDuration,
                        enabled = uiState.selectedMinutes < FocusUiState.MAX_DURATION_MINUTES,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.focus_increase_duration),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = uiState.selectedPreset?.let {
                        stringResource(R.string.focus_selected_preset, it.name)
                    } ?: stringResource(R.string.focus_no_preset_selected),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(32.dp))

                FilledIconButton(
                    onClick = {
                        if (uiState.selectedPreset == null) {
                            showPresetDialog = true
                        } else {
                            onStartClick()
                        }
                    },
                    modifier = Modifier.size(72.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.focus_start),
                        modifier = Modifier.size(36.dp),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = { showPresetDialog = true }) {
                    Text(text = stringResource(R.string.focus_preset_dialog_title))
                }

                Spacer(modifier = Modifier.height(32.dp))
            } else {
                Text(
                    text = stringResource(R.string.focus_manual_mode_active),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 24.dp),
                )
            }

            AccessibilityPermissionCard(
                isGranted = uiState.isAccessibilityPermissionGranted,
                onOpenSettings = onOpenAccessibilitySettings,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(16.dp))

            ManualBlockingCard(
                isEnabled = uiState.isManualBlockingEnabled,
                blockedAppsCount = uiState.manualBlockedAppsCount,
                showEmptyHint = uiState.showManualBlockingEmptyHint,
                onEnabledChanged = onManualBlockingEnabledChanged,
                onEditApps = onOpenManualApps,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    if (showPresetDialog && !uiState.isManualBlockingEnabled) {
        PresetPickerDialog(
            presets = uiState.presets,
            selectedPresetId = uiState.selectedPresetId,
            onPresetSelected = { presetId ->
                onPresetSelected(presetId)
                showPresetDialog = false
            },
            onCreatePreset = {
                showPresetDialog = false
                showCreatePresetDialog = true
            },
            onEditPreset = { preset ->
                presetToEditId = preset.id
            },
            onEditPresetApps = { presetId ->
                showPresetDialog = false
                onEditPresetApps(presetId)
            },
            onDeletePreset = { preset ->
                presetToDeleteId = preset.id
            },
            onDismiss = { showPresetDialog = false },
        )
    }

    presetToEdit?.let { preset ->
        EditPresetDialog(
            preset = preset,
            onConfirm = { name, defaultDurationMinutes ->
                onRenamePreset(preset.id, name)
                onUpdatePresetDefaultDuration(preset.id, defaultDurationMinutes)
                presetToEditId = null
            },
            onEditApps = {
                presetToEditId = null
                showPresetDialog = false
                onEditPresetApps(preset.id)
            },
            onDismiss = { presetToEditId = null },
        )
    }

    presetToDelete?.let { preset ->
        DeletePresetDialog(
            presetName = preset.name,
            onConfirm = {
                onDeletePreset(preset.id)
                presetToDeleteId = null
            },
            onDismiss = { presetToDeleteId = null },
        )
    }

    if (presetToEditId != null && presetToEdit == null) {
        presetToEditId = null
    }
    if (presetToDeleteId != null && presetToDelete == null) {
        presetToDeleteId = null
    }

    if (showCreatePresetDialog) {
        CreatePresetDialog(
            onConfirm = { name ->
                showCreatePresetDialog = false
                onCreatePreset(name)
            },
            onDismiss = { showCreatePresetDialog = false },
        )
    }
}

@Composable
private fun AccessibilityPermissionCard(
    isGranted: Boolean,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.focus_accessibility_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    if (isGranted) {
                        R.string.focus_accessibility_granted
                    } else {
                        R.string.focus_accessibility_missing
                    },
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!isGranted) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onOpenSettings) {
                    Text(text = stringResource(R.string.focus_accessibility_open_settings))
                }
            }
        }
    }
}

@Composable
private fun ManualBlockingCard(
    isEnabled: Boolean,
    blockedAppsCount: Int,
    showEmptyHint: Boolean,
    onEnabledChanged: (Boolean) -> Unit,
    onEditApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.focus_manual_blocking_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = if (isEnabled) {
                            stringResource(R.string.focus_manual_blocking_enabled, blockedAppsCount)
                        } else {
                            stringResource(R.string.focus_manual_blocking_disabled)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = isEnabled,
                    onCheckedChange = onEnabledChanged,
                )
            }

            if (showEmptyHint) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.focus_manual_blocking_empty_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(onClick = onEditApps) {
                Text(text = stringResource(R.string.focus_manual_blocking_edit_apps))
            }
        }
    }
}

@Composable
private fun PresetPickerDialog(
    presets: List<FocusPreset>,
    selectedPresetId: String?,
    onPresetSelected: (String) -> Unit,
    onCreatePreset: () -> Unit,
    onEditPreset: (FocusPreset) -> Unit,
    onEditPresetApps: (String) -> Unit,
    onDeletePreset: (FocusPreset) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.focus_preset_dialog_title)) },
        text = {
            if (presets.isEmpty()) {
                Text(
                    text = stringResource(R.string.focus_preset_dialog_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn {
                    items(presets, key = { it.id }) { preset ->
                        val isSelected = preset.id == selectedPresetId
                        var menuExpanded by remember { mutableStateOf(false) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPresetSelected(preset.id) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 8.dp),
                            ) {
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                )
                                Text(
                                    text = stringResource(
                                        R.string.focus_minutes_value,
                                        preset.defaultDurationMinutes,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Box {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = stringResource(R.string.focus_preset_actions),
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.focus_edit_preset)) },
                                        onClick = {
                                            menuExpanded = false
                                            onEditPreset(preset)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.focus_edit_preset_apps)) },
                                        onClick = {
                                            menuExpanded = false
                                            onEditPresetApps(preset.id)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.focus_delete_preset)) },
                                        onClick = {
                                            menuExpanded = false
                                            onDeletePreset(preset)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCreatePreset) {
                Text(text = stringResource(R.string.focus_create_preset))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.focus_cancel))
            }
        },
    )
}

@Composable
private fun EditPresetDialog(
    preset: FocusPreset,
    onConfirm: (name: String, defaultDurationMinutes: Int) -> Unit,
    onEditApps: () -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable(preset.id) { mutableStateOf(preset.name) }
    var durationMinutes by rememberSaveable(preset.id) {
        mutableStateOf(preset.defaultDurationMinutes.toString())
    }
    val trimmedName = name.trim()
    val parsedDuration = durationMinutes.toIntOrNull()
    val isDurationValid = parsedDuration != null &&
        parsedDuration in FocusUiState.MIN_DURATION_MINUTES..FocusUiState.MAX_DURATION_MINUTES

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.focus_edit_preset)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text(text = stringResource(R.string.focus_preset_name_label)) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = durationMinutes,
                    onValueChange = { durationMinutes = it.filter(Char::isDigit) },
                    singleLine = true,
                    label = { Text(text = stringResource(R.string.focus_default_duration_label)) },
                    supportingText = {
                        Text(
                            text = stringResource(
                                R.string.focus_duration_range_hint,
                                FocusUiState.MIN_DURATION_MINUTES,
                                FocusUiState.MAX_DURATION_MINUTES,
                            ),
                        )
                    },
                    isError = durationMinutes.isNotEmpty() && !isDurationValid,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onEditApps) {
                    Text(text = stringResource(R.string.focus_edit_preset_apps))
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(trimmedName, parsedDuration ?: preset.defaultDurationMinutes) },
                enabled = trimmedName.isNotEmpty() && isDurationValid,
            ) {
                Text(text = stringResource(R.string.focus_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.focus_cancel))
            }
        },
    )
}

@Composable
private fun DeletePresetDialog(
    presetName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.focus_delete_preset_title)) },
        text = { Text(text = stringResource(R.string.focus_delete_preset_message, presetName)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.focus_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.focus_cancel))
            }
        },
    )
}

@Composable
private fun CreatePresetDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    val trimmedName = name.trim()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.focus_create_preset_dialog_title)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text(text = stringResource(R.string.focus_preset_name_label)) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(trimmedName) },
                enabled = trimmedName.isNotEmpty(),
            ) {
                Text(text = stringResource(R.string.focus_create))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.focus_cancel))
            }
        },
    )
}
