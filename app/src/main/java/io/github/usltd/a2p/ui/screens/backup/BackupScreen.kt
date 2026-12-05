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
    Page("Backup & restore", onBack) {
        Issue(state.problem)
        SectionHeader("Backup")
        PreferenceGroup(2) { i -> if (i == 0) NavigationPreference("Export configuration", "JSON", R.drawable.upload, enabled) { write.launch("a2p-config.json") }
            else NavigationPreference("Import configuration", "JSON", R.drawable.download, enabled) { read.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) } }
        SectionHeader("Reset")
        PreferenceGroup(2) { i -> if (i == 0) NavigationPreference("Reset layout", "Order and icons", R.drawable.reset, enabled) { confirm = 1 }
            else NavigationPreference("Reset all", "Features and layout", R.drawable.archive, enabled) { confirm = 2 } }
    }
    if (confirm != 0) AlertDialog(onDismissRequest = { confirm = 0 }, title = { Text("Reset customization?") }, text = { Text(if (confirm == 1) "Reset order and icons?" else "Reset all features, order and icons?") }, confirmButton = { TextButton(onClick = { val choice = confirm; confirm = 0; if (choice == 1) resetLayout() else resetAll() }) { Text("Reset") } }, dismissButton = { TextButton(onClick = { confirm = 0 }) { Text("Cancel") } })
    pendingImport?.let { uri -> AlertDialog(onDismissRequest = { pendingImport = null }, title = { Text("Import configuration?") }, text = { Text("Replace current configuration?") }, confirmButton = { TextButton(onClick = { pendingImport = null; importFile(uri) }) { Text("Import") } }, dismissButton = { TextButton(onClick = { pendingImport = null }) { Text("Cancel") } }) }
}
