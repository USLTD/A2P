package io.github.usltd.a2p.ui.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.navigation.*

@Composable
internal fun DashboardScreen(
    state: DashboardUiState, navigate: (androidx.navigation3.runtime.NavKey) -> Unit,
    onChange: (Feature, Boolean) -> Unit, onApply: () -> Unit, onRequestScope: () -> Unit, onRequestCoreScope: () -> Unit
) {
    val masterLabel = stringResource(R.string.feature_enabled)
    val enabled = state.config[Feature.ENABLED]
    val editable = state.ready && !state.busy
    val needsScope = state.missingScopes.isNotEmpty()
    val eligible = state.ready && state.scopeAvailable && !needsScope && enabled
    Page(stringResource(R.string.app_short), actions = {
        GlyphButton(R.drawable.settings, stringResource(R.string.preferences_title)) { navigate(Preferences) }
    }) {
        ToneCard(color = if (eligible) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CategoryIcon(if (eligible) R.drawable.check else if (state.ready && !enabled) R.drawable.power else R.drawable.warning)
                Column(Modifier.weight(1f)) {
                    Text(stringResource(when {
                        !state.ready -> R.string.setup_required
                        !enabled -> R.string.restoration_disabled
                        !state.scopeAvailable -> R.string.scope_unknown
                        needsScope -> R.string.scope_required
                        state.changed -> R.string.pending_changes
                        else -> R.string.ready
                    }), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(if (state.ready) R.string.module_active else if (state.moduleActive == false) R.string.module_inactive
                        else R.string.configuration_unavailable), style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = enabled, enabled = editable, onCheckedChange = { onChange(Feature.ENABLED, it) },
                    modifier = Modifier.semantics { contentDescription = masterLabel })
            }
            if (!state.ready || !state.scopeAvailable) {
                FilledTonalButton(onClick = { navigate(Diagnostics) }) { Text(stringResource(R.string.action_setup)) }
            } else if (needsScope) {
                state.missingScopes.forEach { Text(targetLabel(it), style = MaterialTheme.typography.bodyMedium) }
                FilledTonalButton(onClick = onRequestScope, enabled = !state.scopeRequestInProgress && editable) {
                    Text(stringResource(if (state.requestingScope) R.string.requesting_scope else R.string.request_scope))
                }
            }
            if (state.coreScopeMissing) {
                Text(stringResource(R.string.core_scope_missing), style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onRequestCoreScope, enabled = !state.scopeRequestInProgress && !state.busy) {
                    Text(stringResource(if (state.requestingCoreScope) R.string.requesting_scope else R.string.request_core_scope))
                }
            }
        }
        if (state.changed) ToneCard(color = MaterialTheme.colorScheme.tertiaryContainer) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Glyph(R.drawable.refresh)
                Column(Modifier.weight(1f)) {
                    state.pendingTargets.forEach { target -> Text(pendingLabel(target, state.rootUnavailable), style = MaterialTheme.typography.bodyMedium) }
                }
                Button(onClick = onApply, enabled = !state.busy) { Text(stringResource(if (state.rootUnavailable) R.string.action_details else R.string.action_apply)) }
            }
        }
        Issue(state.problem)
        SectionHeader(stringResource(R.string.target_settings))
        PreferenceGroup(4) { i ->
            when (i) {
                0 -> SwitchPreference(stringResource(R.string.feature_home), stringResource(R.string.native_home_description), state.config[Feature.HOME], editable && enabled, R.drawable.home) { onChange(Feature.HOME, it) }
                1 -> SwitchPreference(stringResource(R.string.feature_about), null, state.config[Feature.ABOUT], editable && enabled && state.config[Feature.HOME], R.drawable.info) { onChange(Feature.ABOUT, it) }
                2 -> SwitchPreference(stringResource(R.string.feature_display), null, state.config[Feature.DISPLAY], editable && enabled, R.drawable.sun) { onChange(Feature.DISPLAY, it) }
                else -> SwitchPreference(stringResource(R.string.feature_personalize), stringResource(R.string.keep_axion_features), state.config[Feature.PERSONALIZE], editable && enabled && state.config[Feature.HOME], R.drawable.palette) { onChange(Feature.PERSONALIZE, it) }
            }
        }
        SectionHeader(stringResource(R.string.target_system_ui))
        val systemUi = Feature.entries.filter { it.target == HookTarget.SYSTEM_UI }
        PreferenceGroup(systemUi.size) { i ->
            val feature = systemUi[i]
            val icon = when (feature) {
                Feature.VOLUME -> R.drawable.sound
                Feature.QS_SHADE -> R.drawable.mode
                Feature.NATIVE_CHIPS -> R.drawable.bell
                else -> R.drawable.info
            }
            SwitchPreference(stringResource(feature.titleResource),
                if (feature == Feature.NATIVE_CHIPS) stringResource(R.string.native_chips_description) else null,
                state.config[feature], editable && enabled, icon) { onChange(feature, it) }
        }
        Text(stringResource(R.string.experimental), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        SectionHeader(stringResource(R.string.tools_title))
        PreferenceGroup(3) { i -> when(i) {
            0 -> NavigationPreference(stringResource(R.string.updates_title), null, R.drawable.download) { navigate(Updates) }
            1 -> NavigationPreference(stringResource(R.string.backup_title), null, R.drawable.archive) { navigate(Backup) }
            else -> NavigationPreference(stringResource(R.string.diagnostics_title), null, R.drawable.diagnostics) { navigate(Diagnostics) }
        } }
    }
}
