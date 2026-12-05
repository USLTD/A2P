package io.github.usltd.a2p.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.ui.components.FeatureRow
import io.github.usltd.a2p.ui.screens.dashboard.components.FrameworkStatusCard
import io.github.usltd.a2p.ui.screens.dashboard.components.ApplyChangesCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DashboardScreen(state: DashboardUiState, onRefresh: () -> Unit, onRequestScope: () -> Unit,
    onEditHomepage: () -> Unit, save: (Map<Feature, Boolean>, Boolean) -> Unit) {
    val (service, scope, framework, problem, changed, ready, config) = state
    val master = config[Feature.ENABLED]
    val home = config[Feature.HOME]
    var confirmReset by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    Scaffold(topBar = { TopAppBar(title = { Text("A2P") }) }, snackbarHost = { SnackbarHost(snackbar) }) { insets ->
        Column(Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FrameworkStatusCard(ready, framework, scope, service, onRefresh, onRequestScope)
            if (problem.isNotBlank()) Text(problem, color = MaterialTheme.colorScheme.error)
            FeatureRow(Feature.ENABLED, master, ready) { save(mapOf(Feature.ENABLED to it), false) }
            Text("Homepage", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            Card {
                Column {
                    listOf(Feature.HOME, Feature.ACCOUNT, Feature.PERSONALIZE, Feature.ICONS).forEach { f ->
                        FeatureRow(f, config[f], ready && master && (f == Feature.HOME || home), embedded = true) { save(mapOf(f to it), false) }
                        if (f != Feature.ICONS) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
            OutlinedButton(enabled = ready && master && home, onClick = { onEditHomepage() }, modifier = Modifier.fillMaxWidth()) { Text("Edit homepage rows and icons") }
            Text("About phone", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            Card {
                Column {
                    listOf(Feature.ABOUT, Feature.AVATAR, Feature.DETAILS).forEach { f ->
                        FeatureRow(f, config[f], ready && master && (f != Feature.ABOUT || home), embedded = true) { save(mapOf(f to it), false) }
                        if (f != Feature.DETAILS) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
            Text("Display", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            FeatureRow(Feature.DISPLAY, config[Feature.DISPLAY], ready && master) { save(mapOf(Feature.DISPLAY to it), false) }
            Text("Apply changes", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            ApplyChangesCard(changed)
            OutlinedButton(enabled = ready, onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) { Text("Restore v0.5 defaults") }
            Text("Compatibility", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            Text("0.10.0 architecture preview · AxionOS 2.9 · begonia · Android 16. Exact Settings APK hash required. Other ROMs are intentionally left unchanged. No SystemUI or system_server hooks.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
        }
    }
    if (confirmReset) AlertDialog(onDismissRequest = { confirmReset = false }, title = { Text("Restore defaults?") }, text = { Text("Enable all v0.5 features and reset custom homepage ordering and icons. Restart Settings to apply the change.") }, confirmButton = { TextButton(onClick = { save(Feature.entries.associateWith { it.default }, true); confirmReset = false }) { Text("Restore") } }, dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } })
}
