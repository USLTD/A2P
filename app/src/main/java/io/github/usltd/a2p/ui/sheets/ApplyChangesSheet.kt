package io.github.usltd.a2p.ui.sheets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.data.root.*
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ApplyChangesSheet(
    state: DashboardUiState,
    onDismiss: () -> Unit,
    onRestart: (HookTarget) -> Unit,
    onManualComplete: (HookTarget) -> Unit,
) {
    val context = LocalContext.current
    var copiedSettings by remember { mutableStateOf(false) }
    var copiedSystemUi by remember { mutableStateOf(false) }
    var confirmSystemUi by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = { if (!state.busy) onDismiss() }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Apply changes", style = MaterialTheme.typography.headlineMedium)
            if (HookTarget.SETTINGS in state.pendingTargets) {
                SectionHeader("Settings")
                RestartIssue(state, HookTarget.SETTINGS)
                Button(onClick = { onRestart(HookTarget.SETTINGS) }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.busy && state.restartTarget == HookTarget.SETTINGS) "Stopping…" else "Force-stop Settings (root)")
                }
                ToneCard { Text(AffectedApps.adbCommand, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium) }
                OutlinedButton(onClick = { copyText(context, "ADB", AffectedApps.adbCommand); copiedSettings = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (copiedSettings) "Copied" else "Copy ADB command")
                }
                if (copiedSettings) TextButton(onClick = { onManualComplete(HookTarget.SETTINGS) }, enabled = !state.busy) { Text("Confirm command ran") }
            }
            if (state.restartResult == RestartResult.Stopped) Text("Settings force-stopped")
            if (HookTarget.SYSTEM_UI in state.pendingTargets) {
                SectionHeader("System UI")
                RestartIssue(state, HookTarget.SYSTEM_UI)
                Button(onClick = { confirmSystemUi = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.busy && state.restartTarget == HookTarget.SYSTEM_UI) "Restarting…" else "Restart System UI (root)")
                }
                ToneCard { Text(AffectedApps.systemUiAdbCommand, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium) }
                OutlinedButton(onClick = { copyText(context, "ADB System UI", AffectedApps.systemUiAdbCommand); copiedSystemUi = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                    Text("Copy root ADB command")
                }
                OutlinedButton(onClick = { copyText(context, "ADB reboot", AffectedApps.rebootCommand) }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                    Text("Copy reboot command")
                }
                TextButton(onClick = { onManualComplete(HookTarget.SYSTEM_UI) }, enabled = !state.busy) {
                    Text(if (copiedSystemUi) "Confirm restarted" else "Confirm rebooted")
                }
            }
            if (state.restartResult == RestartResult.Restarted) Text("System UI restarted")
            if (!state.changed && state.restartResult == null) Text("No pending changes")
            FilledTonalButton(onClick = { openSettings(context); onDismiss() }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Open Settings") }
            TextButton(onClick = onDismiss, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Close") }
        }
    }
    if (confirmSystemUi) AlertDialog(
        onDismissRequest = { confirmSystemUi = false },
        title = { Text("Restart System UI?") },
        text = { Text("The status bar, shade and navigation will briefly disappear.") },
        confirmButton = { TextButton(onClick = { confirmSystemUi = false; onRestart(HookTarget.SYSTEM_UI) }) { Text("Restart") } },
        dismissButton = { TextButton(onClick = { confirmSystemUi = false }) { Text("Cancel") } }
    )
}

@Composable
private fun RestartIssue(state: DashboardUiState, target: HookTarget) {
    if (state.restartTarget != target) return
    when (val result = state.restartResult) {
        RestartResult.NoRoot -> Issue("Root unavailable or denied")
        is RestartResult.Failed -> Issue(result.message)
        else -> Unit
    }
}
