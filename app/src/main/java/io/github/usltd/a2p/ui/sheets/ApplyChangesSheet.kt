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
import io.github.usltd.a2p.data.root.*
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ApplyChangesSheet(state: DashboardUiState, onDismiss: () -> Unit, onRestart: () -> Unit, onManualComplete: () -> Unit) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = { if (!state.busy) onDismiss() }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Apply changes", style = MaterialTheme.typography.headlineMedium)
            Text("Force-stop Settings, then reopen it.")
            Text("Affected apps: ${AffectedApps.packages.joinToString()}", style = MaterialTheme.typography.bodySmall)
            when (val result = state.restartResult) {
                RestartResult.Stopped -> ToneCard(color = MaterialTheme.colorScheme.primaryContainer) { Text("Settings force-stopped", style = MaterialTheme.typography.titleMedium); Text("Open Settings to reload changes.") }
                RestartResult.NoRoot -> Issue("Root unavailable or denied.")
                is RestartResult.Failed -> Issue(result.message)
                null -> Unit
            }
            if (state.restartResult != RestartResult.Stopped) {
                Button(onClick = onRestart, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { if (state.busy) { CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp); Spacer(Modifier.width(8.dp)) }; Text(if (state.busy) "Stopping…" else "Force-stop Settings (root)") }
                SectionHeader("ADB")
                ToneCard { Text(AffectedApps.adbCommand, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium) }
                Text("Run on an authorized ADB host.", style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { copyText(context, "Force-stop affected apps", AffectedApps.adbCommand); copied = true }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text(if (copied) "ADB command copied" else "Copy ADB command") }
                if (copied && state.changed) TextButton(onClick = onManualComplete, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Confirm command ran") }
            }
            FilledTonalButton(onClick = { openSettings(context); onDismiss() }, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Open Settings") }
            TextButton(onClick = onDismiss, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text("Later") }
        }
    }
}
