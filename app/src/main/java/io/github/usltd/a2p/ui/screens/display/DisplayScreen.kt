package io.github.usltd.a2p.ui.screens.display

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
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
    Page(stringResource(R.string.display_title), onBack) {
        Issue(state.problem)
        PreferenceGroup(1) { FeaturePreference(Feature.DISPLAY, state.config[Feature.DISPLAY], state.ready && state.config[Feature.ENABLED] && !state.busy, onChange) }
        SectionHeader(stringResource(R.string.appearance_preview))
        val moved = state.config[Feature.DISPLAY]
        PreferenceGroup(if (moved) 3 else 2) { i -> when(i) {
            0 -> PreferenceRow(stringResource(R.string.dark_theme), icon = R.drawable.mode)
            1 -> PreferenceRow(stringResource(R.string.display_size_text), icon = R.drawable.sun) { Glyph(R.drawable.forward) }
            else -> PreferenceRow(stringResource(R.string.screen_saver), icon = R.drawable.wallpaper) { Glyph(R.drawable.forward) }
        } }
        if (!moved) {
            SectionHeader(stringResource(R.string.home_other_display))
            PreferenceGroup(1) { PreferenceRow(stringResource(R.string.screen_saver), icon = R.drawable.wallpaper) { Glyph(R.drawable.forward) } }
        }
    }
}
