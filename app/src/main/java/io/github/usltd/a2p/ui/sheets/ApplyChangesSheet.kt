package io.github.usltd.a2p.ui.sheets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.data.root.RestartResult
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ApplyChangesSheet(
    state: DashboardUiState,
    onDismiss: () -> Unit,
    onRestart: (HookTarget) -> Unit,
) {
    var confirmSystemUi by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = { if (!state.busy) onDismiss() }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Apply changes", style = MaterialTheme.typography.headlineMedium)
            if (state.rootUnavailable && state.changed) Text("Root unavailable")
            for (target in state.pendingTargets) {
                val restarting = state.busy && state.restartTarget == target
                val pending = when {
                    restarting -> "Restarting…"
                    target == HookTarget.SYSTEM_UI && state.rootUnavailable -> "Pending reboot"
                    else -> "Pending ${target.label} restart"
                }
                ToneCard {
                    Text(target.label, style = MaterialTheme.typography.titleMedium)
                    Text(pending)
                    if (state.restartTarget == target && state.restartResult is RestartResult.Failed) {
                        Issue(state.restartResult.message)
                    }
                    if (!state.rootUnavailable) {
                        Button(
                            onClick = {
                                if (target == HookTarget.SYSTEM_UI) confirmSystemUi = true
                                else onRestart(target)
                            },
                            enabled = !state.busy,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (restarting) "Restarting…" else "Restart ${target.label}") }
                    }
                }
            }
            if (state.restartResult == RestartResult.Stopped) Text("Settings restart applied")
            if (state.restartResult == RestartResult.Restarted) Text("System UI restarted")
            if (!state.changed && state.restartResult == null) Text("No pending changes")
            if (state.rootUnavailable && state.changed) TextButton(
                onClick = {
                    val target = state.pendingTargets.firstOrNull()
                    if (target == HookTarget.SYSTEM_UI) confirmSystemUi = true
                    else if (target != null) onRestart(target)
                },
                enabled = !state.busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Retry root") }
            TextButton(onClick = onDismiss, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Close") }
        }
    }
    if (confirmSystemUi) AlertDialog(
        onDismissRequest = { confirmSystemUi = false },
        title = { Text("Restart System UI?") },
        text = { Text("The status bar and navigation will briefly disappear.") },
        confirmButton = { TextButton(onClick = { confirmSystemUi = false; onRestart(HookTarget.SYSTEM_UI) }) { Text("Restart") } },
        dismissButton = { TextButton(onClick = { confirmSystemUi = false }) { Text("Cancel") } }
    )
}
