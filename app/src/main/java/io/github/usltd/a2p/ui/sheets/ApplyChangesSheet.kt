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
    onRestart: () -> Unit,
    onManualComplete: (HookTarget) -> Unit,
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = { if (!state.busy) onDismiss() }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Apply changes", style = MaterialTheme.typography.headlineMedium)
            if (HookTarget.SETTINGS in state.pendingTargets) {
                SectionHeader("Settings")
                when (val result = state.restartResult) {
                    RestartResult.NoRoot -> Issue("Root unavailable or denied")
                    is RestartResult.Failed -> Issue(result.message)
                    else -> Unit
                }
                Button(onClick = onRestart, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (state.busy) "Stopping…" else "Force-stop Settings (root)")
                }
                ToneCard { Text(AffectedApps.adbCommand, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium) }
                OutlinedButton(onClick = { copyText(context, "ADB", AffectedApps.adbCommand); copied = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (copied) "Copied" else "Copy ADB command")
                }
                if (copied) TextButton(onClick = { onManualComplete(HookTarget.SETTINGS) }, enabled = !state.busy) { Text("Confirm command ran") }
            }
            if (state.restartResult == RestartResult.Stopped) Text("Settings force-stopped")
            if (HookTarget.SYSTEM_UI in state.pendingTargets) {
                SectionHeader("System UI")
                Text("Reboot to apply System UI changes.")
                OutlinedButton(onClick = { copyText(context, "ADB reboot", "adb reboot") }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                    Text("Copy reboot command")
                }
                TextButton(onClick = { onManualComplete(HookTarget.SYSTEM_UI) }, enabled = !state.busy) { Text("Confirm rebooted") }
            }
            if (!state.changed && state.restartResult != RestartResult.Stopped) Text("No pending changes")
            FilledTonalButton(onClick = { openSettings(context); onDismiss() }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Open Settings") }
            TextButton(onClick = onDismiss, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Close") }
        }
    }
}
