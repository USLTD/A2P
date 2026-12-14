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
    Page(stringResource(R.string.app_short), actions = { GlyphButton(R.drawable.settings, stringResource(R.string.preferences_title)) { navigate(Preferences) } }) {
        Text(stringResource(R.string.app_expansion), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (state.changed) ToneCard(color = MaterialTheme.colorScheme.tertiaryContainer) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Glyph(R.drawable.refresh)
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.pending_changes), style = MaterialTheme.typography.titleMedium)
                    state.pendingTargets.forEach { target ->
                        Text(pendingLabel(target, state.rootUnavailable), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Button(onClick = onApply, enabled = !state.busy) { Text(if (state.rootUnavailable) stringResource(R.string.action_details) else stringResource(R.string.action_apply)) }
            }
        }
        ToneCard(color = if (state.ready && state.scopeAvailable && state.missingScopes.isEmpty()) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CategoryIcon(if (state.ready && state.scopeAvailable && state.missingScopes.isEmpty()) R.drawable.check else R.drawable.warning, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
                Column(Modifier.weight(1f)) {
                    Text(stringResource(when {
                        !state.ready -> R.string.setup_required
                        !state.scopeAvailable -> R.string.scope_unknown
                        state.missingScopes.isNotEmpty() -> R.string.scope_required
                        else -> R.string.ready
                    }), style = MaterialTheme.typography.headlineMedium)
                    Text(stringResource(when {
                        state.ready -> R.string.module_active
                        !state.service -> R.string.framework_unavailable
                        state.moduleActive == false -> R.string.module_inactive
                        else -> R.string.configuration_unavailable
                    }), style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (!state.ready || !state.scopeAvailable) FilledTonalButton(onClick = { navigate(Diagnostics) }) { Text(stringResource(R.string.action_setup)) }
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = .12f))
            SwitchPreference(stringResource(R.string.feature_enabled), null, state.config[Feature.ENABLED], state.ready && !state.busy, R.drawable.power, onEnable)
        }
        if (state.ready && state.missingScopes.isNotEmpty()) ToneCard {
            Text(stringResource(R.string.scope_required), style = MaterialTheme.typography.titleMedium)
            state.missingScopes.forEach { Text(targetLabel(it)) }
            FilledTonalButton(onClick = onRequestScope, enabled = state.scopeAvailable && !state.requestingScope) { Text(stringResource(R.string.request_scope)) }
        }
        Issue(state.problem)
        SectionHeader(stringResource(R.string.target_settings))
        PreferenceGroup(1) { PreferenceRow(stringResource(R.string.scope_label), stringResource(state.targetScopeStatus(HookTarget.SETTINGS).labelResource)) }
        PreferenceGroup(3) { i -> when(i) {
            0 -> NavigationPreference(stringResource(R.string.homepage_title), stringResource(R.string.layout_icons), R.drawable.home) { navigate(Homepage) }
            1 -> NavigationPreference(stringResource(R.string.about_phone_title), stringResource(R.string.layout_details), R.drawable.phone) { navigate(AboutPhone) }
            else -> NavigationPreference(stringResource(R.string.display_title), stringResource(R.string.screen_saver), R.drawable.sun) { navigate(Display) }
        } }
        SectionHeader(stringResource(R.string.target_system_ui))
        PreferenceGroup(1) { PreferenceRow(stringResource(R.string.scope_label), stringResource(state.targetScopeStatus(HookTarget.SYSTEM_UI).labelResource)) }
        val systemUiFeatures = Feature.entries.filter { it.target == HookTarget.SYSTEM_UI }
        PreferenceGroup(systemUiFeatures.size) { i ->
            val feature = systemUiFeatures[i]
            FeaturePreference(feature, state.config[feature],
                state.ready && state.config[Feature.ENABLED] && !state.busy) { onSystemUiChange(feature, it) }
        }
        SectionHeader(stringResource(R.string.tools_title))
        PreferenceGroup(4) { i -> when(i) {
            0 -> NavigationPreference(stringResource(R.string.diagnostics_title), null, R.drawable.diagnostics) { navigate(Diagnostics) }
            1 -> NavigationPreference(stringResource(R.string.backup_title), null, R.drawable.archive) { navigate(Backup) }
            2 -> NavigationPreference(stringResource(R.string.apply_title), null, R.drawable.refresh, !state.busy, onApply)
            else -> NavigationPreference(stringResource(R.string.updates_title), null, R.drawable.download) { navigate(Updates) }
        } }
    }
}
