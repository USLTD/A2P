package io.github.usltd.a2p.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.navigation.*

@Composable
internal fun DashboardScreen(state: DashboardUiState, navigate: (androidx.navigation3.runtime.NavKey) -> Unit, onEnable: (Boolean) -> Unit, onApply: () -> Unit, onSystemUiChange: (Feature, Boolean) -> Unit, onRequestScope: () -> Unit) {
    Page("A2P", actions = { GlyphButton(R.drawable.settings, "Application preferences") { navigate(Preferences) } }) {
        Text("Axion to Pixel", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (state.changed) ToneCard(color = MaterialTheme.colorScheme.tertiaryContainer) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Glyph(R.drawable.refresh)
                Column(Modifier.weight(1f)) {
                    Text("Pending changes", style = MaterialTheme.typography.titleMedium)
                    Text(state.pendingTargets.joinToString("\n") { target ->
                        if (state.rootUnavailable && target == HookTarget.SYSTEM_UI) "Pending reboot"
                        else "Pending ${target.label} restart"
                    }, style = MaterialTheme.typography.bodyMedium)
                }
                Button(onClick = onApply, enabled = !state.busy) { Text(if (state.rootUnavailable) "Details" else "Apply") }
            }
        }
        ToneCard(color = if (state.ready) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CategoryIcon(if (state.ready) R.drawable.check else R.drawable.warning, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
                Column(Modifier.weight(1f)) {
                    Text(if (state.ready) "Ready" else "Setup required", style = MaterialTheme.typography.headlineMedium)
                    Text(when { state.ready && state.missingScopes.isNotEmpty() -> "Scope required"; state.ready -> "Module active"; !state.service -> "Xposed framework unavailable"; state.moduleActive == false -> "Module inactive"; else -> "Configuration unavailable" }, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (!state.ready) FilledTonalButton(onClick = { navigate(Diagnostics) }) { Text("Set up") }
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .12f))
            SwitchPreference("Enable A2P", null, state.config[Feature.ENABLED], state.ready && !state.busy, R.drawable.power, onEnable)
        }
        if (state.ready && state.missingScopes.isNotEmpty()) ToneCard {
            Text("Scope required", style = MaterialTheme.typography.titleMedium)
            Text(state.missingScopes.joinToString { it.label })
            FilledTonalButton(onClick = onRequestScope, enabled = state.scopeAvailable && !state.requestingScope) { Text("Request scope") }
        }
        Issue(state.problem)
        SectionHeader("Settings")
        PreferenceGroup(3) { i -> when(i) {
            0 -> NavigationPreference("Homepage", "Layout and icons", R.drawable.home) { navigate(Homepage) }
            1 -> NavigationPreference("About phone", "Layout and details", R.drawable.phone) { navigate(AboutPhone) }
            else -> NavigationPreference("Display", "Screen saver", R.drawable.sun) { navigate(Display) }
        } }
        SectionHeader("System UI")
        val systemUiFeatures = Feature.entries.filter { it.target == HookTarget.SYSTEM_UI }
        PreferenceGroup(systemUiFeatures.size) { i ->
            val feature = systemUiFeatures[i]
            FeaturePreference(feature, state.config[feature],
                state.ready && state.config[Feature.ENABLED] && !state.busy) { onSystemUiChange(feature, it) }
        }
        SectionHeader("Tools")
        PreferenceGroup(4) { i -> when(i) {
            0 -> NavigationPreference("Diagnostics", null, R.drawable.diagnostics) { navigate(Diagnostics) }
            1 -> NavigationPreference("Backup & restore", null, R.drawable.archive) { navigate(Backup) }
            2 -> NavigationPreference("Apply changes", null, R.drawable.refresh, !state.busy, onApply)
            else -> NavigationPreference(stringResource(R.string.updates_title), null, R.drawable.download) { navigate(Updates) }
        } }
    }
}
