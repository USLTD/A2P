package io.github.usltd.a2p.ui.screens.display

import androidx.compose.runtime.Composable
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.ui.components.FeaturePreference
import io.github.usltd.a2p.ui.components.Glyph
import io.github.usltd.a2p.ui.components.Issue
import io.github.usltd.a2p.ui.components.Page
import io.github.usltd.a2p.ui.components.PreferenceGroup
import io.github.usltd.a2p.ui.components.PreferenceRow
import io.github.usltd.a2p.ui.components.SectionHeader
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@Composable
internal fun DisplayScreen(state: DashboardUiState, onBack: () -> Unit, onChange: (Boolean) -> Unit) {
    Page("Display", onBack) {
        Issue(state.problem)
        PreferenceGroup(1) { FeaturePreference(Feature.DISPLAY, state.config[Feature.DISPLAY], state.ready && state.config[Feature.ENABLED] && !state.busy, onChange) }
        SectionHeader("Appearance preview")
        val moved = state.config[Feature.DISPLAY]
        PreferenceGroup(if (moved) 3 else 2) { i -> when(i) {
            0 -> PreferenceRow("Dark theme", icon = R.drawable.mode)
            1 -> PreferenceRow("Display size and text", icon = R.drawable.sun) { Glyph(R.drawable.forward) }
            else -> PreferenceRow("Screen saver", icon = R.drawable.wallpaper) { Glyph(R.drawable.check) }
        } }
    }
}
