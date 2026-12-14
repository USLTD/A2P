package io.github.usltd.a2p.ui.screens.backup

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import io.github.usltd.a2p.R
import io.github.usltd.a2p.ui.components.Issue
import io.github.usltd.a2p.ui.components.NavigationPreference
import io.github.usltd.a2p.ui.components.Page
import io.github.usltd.a2p.ui.components.PreferenceGroup
import io.github.usltd.a2p.ui.components.SectionHeader
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@Composable
internal fun BackupScreen(state: DashboardUiState, onBack: () -> Unit, export: (Uri) -> Unit, importFile: (Uri) -> Unit, resetLayout: () -> Unit, resetAll: () -> Unit) {
    val write = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> uri?.let(export) }
    var pendingImport by rememberSaveable { mutableStateOf<Uri?>(null) }
    val read = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> pendingImport = uri }
    var confirm by rememberSaveable { mutableIntStateOf(0) }
    val enabled = state.ready && !state.busy
    Page(stringResource(R.string.backup_title), onBack) {
        Issue(state.problem)
        SectionHeader(stringResource(R.string.backup_section))
        PreferenceGroup(2) { i -> if (i == 0) NavigationPreference(stringResource(R.string.export_config), "JSON", R.drawable.upload, enabled) { write.launch("a2p-config.json") }
            else NavigationPreference(stringResource(R.string.import_config), "JSON", R.drawable.download, enabled) { read.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) } }
        SectionHeader(stringResource(R.string.action_reset))
        PreferenceGroup(2) { i -> if (i == 0) NavigationPreference(stringResource(R.string.reset_layout), stringResource(R.string.order_icons), R.drawable.reset, enabled) { confirm = 1 }
            else NavigationPreference(stringResource(R.string.reset_all), stringResource(R.string.features_layout), R.drawable.archive, enabled) { confirm = 2 } }
    }
    if (confirm != 0) AlertDialog(onDismissRequest = { confirm = 0 }, title = { Text(stringResource(R.string.reset_customization)) }, text = { Text(if (confirm == 1) stringResource(R.string.reset_order_icons) else stringResource(R.string.reset_all_body)) }, confirmButton = { TextButton(onClick = { val choice = confirm; confirm = 0; if (choice == 1) resetLayout() else resetAll() }) { Text(stringResource(R.string.action_reset)) } }, dismissButton = { TextButton(onClick = { confirm = 0 }) { Text(stringResource(R.string.action_cancel)) } })
    pendingImport?.let { uri -> AlertDialog(onDismissRequest = { pendingImport = null }, title = { Text(stringResource(R.string.import_title)) }, text = { Text(stringResource(R.string.import_body)) }, confirmButton = { TextButton(onClick = { pendingImport = null; importFile(uri) }) { Text(stringResource(R.string.action_import)) } }, dismissButton = { TextButton(onClick = { pendingImport = null }) { Text(stringResource(R.string.action_cancel)) } }) }
}
