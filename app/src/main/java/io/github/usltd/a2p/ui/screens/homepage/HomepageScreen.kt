package io.github.usltd.a2p.ui.screens.homepage

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState
import io.github.usltd.a2p.ui.screens.homepage.components.HomepagePreview

@Composable
internal fun HomepageScreen(state: DashboardUiState, onBack: () -> Unit, onEdit: () -> Unit, onChange: (Feature, Boolean) -> Unit, onReset: () -> Unit) {
    val master = state.ready && state.config[Feature.ENABLED] && !state.busy
    val home = state.config[Feature.HOME]
    var reset by rememberSaveable { mutableStateOf(false) }
    var full by rememberSaveable { mutableStateOf(false) }
    Page(stringResource(R.string.homepage_title), onBack, actions = {
        GlyphButton(R.drawable.reset, stringResource(R.string.reset_section), master) { reset = true }
    }) {
        Issue(state.problem)
        PreferenceGroup(1) {
            SwitchPreference(stringResource(R.string.feature_home), null, home, master, R.drawable.home) { onChange(Feature.HOME, it) }
        }
        if (home) {
            SectionHeader(stringResource(R.string.home_customization))
            PreferenceGroup(2) { i ->
                if (i == 0) FeaturePreference(Feature.PERSONALIZE, state.config[Feature.PERSONALIZE], master) { onChange(Feature.PERSONALIZE, it) }
                else NavigationPreference(stringResource(R.string.edit_layout), stringResource(R.string.order_icons), R.drawable.drag, master, onEdit)
            }
            SectionHeader(stringResource(R.string.preview_title))
            HomepagePreview(state.config.layout, state.config[Feature.ACCOUNT], state.config[Feature.PERSONALIZE], full)
            TextButton(onClick = { full = !full }) {
                Text(stringResource(if (full) R.string.home_show_less else R.string.home_full_preview))
            }
        } else Text(stringResource(R.string.axion_homepage), style = MaterialTheme.typography.bodyMedium)
    }
    if (reset) AlertDialog(
        onDismissRequest = { reset = false },
        title = { Text(stringResource(R.string.reset_home_title)) },
        text = { Text(stringResource(R.string.reset_home_body)) },
        confirmButton = { TextButton(onClick = { reset = false; onReset() }) { Text(stringResource(R.string.action_reset)) } },
        dismissButton = { TextButton(onClick = { reset = false }) { Text(stringResource(R.string.action_cancel)) } }
    )
}
