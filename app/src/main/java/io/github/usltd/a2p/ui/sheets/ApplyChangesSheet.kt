package io.github.usltd.a2p.ui.sheets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.usltd.a2p.R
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
            Text(stringResource(R.string.apply_title), style = MaterialTheme.typography.headlineMedium)
            if (state.rootUnavailable && state.changed) Text(stringResource(R.string.root_unavailable))
            for (target in state.pendingTargets) {
                val restarting = state.busy && state.restartTarget == target
                val pending = when {
                    restarting -> stringResource(R.string.restarting)
                    target == HookTarget.SYSTEM_UI && state.rootUnavailable -> stringResource(R.string.pending_reboot)
                    else -> pendingLabel(target, state.rootUnavailable)
                }
                ToneCard {
                    Text(targetLabel(target), style = MaterialTheme.typography.titleMedium)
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
                        ) { Text(if (restarting) stringResource(R.string.restarting) else stringResource(R.string.restart_target, targetLabel(target))) }
                    }
                }
            }
            if (state.restartResult == RestartResult.Stopped) Text(stringResource(R.string.settings_restarted))
            if (state.restartResult == RestartResult.Restarted) Text(stringResource(R.string.system_ui_restarted))
            if (!state.changed && state.restartResult == null) Text(stringResource(R.string.no_pending))
            if (state.rootUnavailable && state.changed) TextButton(
                onClick = {
                    val target = state.pendingTargets.firstOrNull()
                    if (target == HookTarget.SYSTEM_UI) confirmSystemUi = true
                    else if (target != null) onRestart(target)
                },
                enabled = !state.busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.retry_root)) }
            TextButton(onClick = onDismiss, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.action_close)) }
        }
    }
    if (confirmSystemUi) AlertDialog(
        onDismissRequest = { confirmSystemUi = false },
        title = { Text(stringResource(R.string.restart_system_ui)) },
        text = { Text(stringResource(R.string.restart_warning)) },
        confirmButton = { TextButton(onClick = { confirmSystemUi = false; onRestart(HookTarget.SYSTEM_UI) }) { Text(stringResource(R.string.action_restart)) } },
        dismissButton = { TextButton(onClick = { confirmSystemUi = false }) { Text(stringResource(R.string.action_cancel)) } }
    )
}
