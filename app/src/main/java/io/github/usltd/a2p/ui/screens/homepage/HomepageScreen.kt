package io.github.usltd.a2p.ui.screens.homepage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.core.config.HomeCatalog
import io.github.usltd.a2p.core.config.HomeRow
import io.github.usltd.a2p.core.config.RowStyle
import io.github.usltd.a2p.core.config.completeOrder
import io.github.usltd.a2p.ui.components.FeaturePreference
import io.github.usltd.a2p.ui.components.Glyph
import io.github.usltd.a2p.ui.components.GlyphButton
import io.github.usltd.a2p.ui.components.Issue
import io.github.usltd.a2p.ui.components.NavigationPreference
import io.github.usltd.a2p.ui.components.Page
import io.github.usltd.a2p.ui.components.PreferenceGroup
import io.github.usltd.a2p.ui.components.RowIcon
import io.github.usltd.a2p.ui.components.SectionHeader
import io.github.usltd.a2p.ui.components.SwitchPreference
import io.github.usltd.a2p.ui.components.ToneCard
import io.github.usltd.a2p.ui.components.titleResource
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@Composable
internal fun HomepageScreen(state: DashboardUiState, onBack: () -> Unit, onEdit: () -> Unit, onChange: (Feature, Boolean) -> Unit, onReset: () -> Unit) {
    val master = state.ready && state.config[Feature.ENABLED] && !state.busy
    val home = state.config[Feature.HOME]
    var reset by remember { mutableStateOf(false) }
    Page(stringResource(R.string.homepage_title), onBack, actions = { GlyphButton(R.drawable.reset, stringResource(R.string.reset_section), master) { reset = true } }) {
        SectionHeader(stringResource(R.string.preview_title))
        ToneCard {
            if (home) {
                val ordered = completeOrder(state.config.layout.groups, HomeCatalog.defaultGroups(state.config[Feature.ACCOUNT]))
                val sample = ordered.flatMap { key ->
                    val group = HomeCatalog.groupsByKey.getValue(key)
                    if (group.rows.isEmpty()) listOf(HomeRow("top_level_accounts", "Google account")) else
                        completeOrder(state.config.layout.rows[key].orEmpty(), group.rows.map { it.key }).map { k -> HomeCatalog.rowsByKey.getValue(k) }
                            .filter { it.key != "personalize" || state.config[Feature.PERSONALIZE] }
                }.take(4)
                sample.forEach { row -> Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) { RowIcon(row, state.config.layout.styles[row.key] ?: RowStyle()); Text(row.label, Modifier.weight(1f)); Glyph(R.drawable.forward) } }
            } else Text(stringResource(R.string.axion_homepage))
        }
        Issue(state.problem)
        val flags = listOf(Feature.HOME, Feature.ACCOUNT, Feature.PERSONALIZE, Feature.ICONS)
        PreferenceGroup(flags.size) { i ->
            val feature = flags[i]
            val orderOverride = feature == Feature.ACCOUNT && state.config.layout.groups.isNotEmpty()
            if (orderOverride) SwitchPreference(stringResource(feature.titleResource), stringResource(R.string.custom_order), state.config[feature], false) {}
            else FeaturePreference(feature, state.config[feature], master && (feature == Feature.HOME || home)) { onChange(feature, it) }
        }
        PreferenceGroup(1) { NavigationPreference(stringResource(R.string.edit_layout), stringResource(R.string.order_icons), R.drawable.drag, master && home, onEdit) }
        if (!home) Text(stringResource(R.string.native_home_required), style = MaterialTheme.typography.bodySmall)
    }
    if (reset) AlertDialog(onDismissRequest = { reset = false }, title = { Text(stringResource(R.string.reset_home_title)) }, text = { Text(stringResource(R.string.reset_home_body)) }, confirmButton = { TextButton(onClick = { reset = false; onReset() }) { Text(stringResource(R.string.action_reset)) } }, dismissButton = { TextButton(onClick = { reset = false }) { Text(stringResource(R.string.action_cancel)) } })
}
