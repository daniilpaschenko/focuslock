package com.example.focuslock.feature.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.focuslock.R
import kotlinx.coroutines.launch

@Composable
fun FocusRoute(
    onOpenPresetApps: (presetId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FocusViewModel = hiltViewModel(),
) {
    var selectedMinutes by rememberSaveable { mutableIntStateOf(DEFAULT_DURATION_MINUTES) }
    var showPresetDialog by rememberSaveable { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    FocusScreen(
        selectedMinutes = selectedMinutes,
        onDecreaseDuration = {
            selectedMinutes = (selectedMinutes - DURATION_STEP_MINUTES).coerceAtLeast(MIN_DURATION_MINUTES)
        },
        onIncreaseDuration = {
            selectedMinutes = (selectedMinutes + DURATION_STEP_MINUTES).coerceAtMost(MAX_DURATION_MINUTES)
        },
        onStartClick = { showPresetDialog = true },
        modifier = modifier,
    )

    if (showPresetDialog) {
        PresetPickerDialog(
            onDismiss = { showPresetDialog = false },
            onCreatePreset = {
                showPresetDialog = false
                coroutineScope.launch {
                    val presetId = viewModel.createPreset(selectedMinutes)
                    onOpenPresetApps(presetId)
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusScreen(
    selectedMinutes: Int,
    onDecreaseDuration: () -> Unit,
    onIncreaseDuration: () -> Unit,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(text = stringResource(R.string.focus_title)) })
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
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
                    enabled = selectedMinutes > MIN_DURATION_MINUTES,
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = stringResource(R.string.focus_decrease_duration),
                    )
                }

                Text(
                    text = stringResource(R.string.focus_minutes_value, selectedMinutes),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.SemiBold,
                )

                IconButton(
                    onClick = onIncreaseDuration,
                    enabled = selectedMinutes < MAX_DURATION_MINUTES,
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.focus_increase_duration),
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            FilledIconButton(
                onClick = onStartClick,
                modifier = Modifier.size(72.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = stringResource(R.string.focus_start),
                    modifier = Modifier.size(36.dp),
                )
            }
        }
    }
}

@Composable
private fun PresetPickerDialog(
    onDismiss: () -> Unit,
    onCreatePreset: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.focus_preset_dialog_title)) },
        text = {
            Text(
                text = stringResource(R.string.focus_preset_dialog_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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

private const val DEFAULT_DURATION_MINUTES = 25
private const val MIN_DURATION_MINUTES = 5
private const val MAX_DURATION_MINUTES = 180
private const val DURATION_STEP_MINUTES = 5
