package io.github.usltd.a2p.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.NavDisplay
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.ui.screens.dashboard.*
import io.github.usltd.a2p.ui.screens.diagnostics.DiagnosticsScreen
import io.github.usltd.a2p.ui.screens.backup.BackupScreen
import io.github.usltd.a2p.ui.screens.preferences.PreferencesScreen
import io.github.usltd.a2p.ui.sheets.ApplyChangesSheet
import io.github.usltd.a2p.ui.screens.updates.UpdateScreen
import io.github.usltd.a2p.ui.screens.updates.UpdateViewModel

@Composable
internal fun A2PNavHost(viewModel: DashboardViewModel, updateViewModel: UpdateViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(Dashboard)
    var apply by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    fun pop() { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
    fun restoreLegacyNavigation() { while (backStack.size > 1) pop() }
    fun navigate(key: NavKey) { if (backStack.lastOrNull() != key) backStack.add(key) }
    fun change(f: Feature, checked: Boolean) { viewModel.saveFlags(mapOf(f to checked)) }
    LaunchedEffect(state.message) {
        if (state.message.isNotBlank()) { snackbar.showSnackbar(state.message); viewModel.clearMessage() }
    }
    Box(Modifier.fillMaxSize()) {
        NavDisplay(backStack = backStack, onBack = { pop() },
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
            entryProvider = entryProvider {
                entry<Dashboard> { DashboardScreen(state, ::navigate, ::change, { viewModel.dismissRestartResult(); apply = true }, viewModel::requestScope, { viewModel.requestCoreScope() }) }
                entry<Homepage> { LaunchedEffect(Unit) { restoreLegacyNavigation() } }
                entry<HomepageEditor> { LaunchedEffect(Unit) { restoreLegacyNavigation() } }
                entry<AboutPhone> { LaunchedEffect(Unit) { restoreLegacyNavigation() } }
                entry<Display> { LaunchedEffect(Unit) { restoreLegacyNavigation() } }
                entry<SystemUi> { LaunchedEffect(Unit) { restoreLegacyNavigation() } }
                entry<Diagnostics> { DiagnosticsScreen(state, ::pop, { viewModel.refresh() }, viewModel::requestScope, { viewModel.requestCoreScope() }) }
                entry<Backup> { BackupScreen(state, ::pop, { viewModel.exportConfiguration(it) }, { viewModel.importConfiguration(it) }, { viewModel.resetAll() }) }
                entry<Updates> { UpdateScreen(updateViewModel, ::pop) }
                entry<Preferences> { PreferencesScreen(appearance, ::pop, viewModel::updateAppearance) }
            }
        )
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
    }
    if (apply) ApplyChangesSheet(state, { apply = false; viewModel.dismissRestartResult() }, viewModel::restartAffected)
}
