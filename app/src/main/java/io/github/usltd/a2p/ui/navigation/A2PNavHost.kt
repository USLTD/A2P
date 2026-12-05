package io.github.usltd.a2p.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.ui.screens.dashboard.DashboardScreen
import io.github.usltd.a2p.ui.screens.dashboard.DashboardViewModel
import io.github.usltd.a2p.ui.screens.homepage.HomepageEditorScreen

@Composable
internal fun A2PNavHost(viewModel: DashboardViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val backStack = rememberNavBackStack(Dashboard)
    fun pop() { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }

    NavDisplay(
        backStack = backStack,
        onBack = { pop() },
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
        entryProvider = entryProvider {
            entry<Dashboard> {
                DashboardScreen(state, onRefresh = { viewModel.refresh() },
                    onRequestScope = viewModel::requestScope,
                    onEditHomepage = { if (backStack.lastOrNull() != HomepageEditor) backStack.add(HomepageEditor) },
                    save = viewModel::saveFlags)
            }
            entry<HomepageEditor> {
                HomepageEditorScreen(state.config.layout, state.config[Feature.ACCOUNT],
                    state.ready && state.config[Feature.ENABLED] && state.config[Feature.HOME],
                    onBack = { pop() }, onSave = viewModel::saveLayout)
            }
        },
    )
}
