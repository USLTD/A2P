package io.github.usltd.a2p.ui.screens.systemui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@Composable
internal fun SystemUiScreen(state: DashboardUiState, onBack: () -> Unit,
    onChange: (Feature, Boolean) -> Unit, onRequestScope: () -> Unit) {
    Page(stringResource(R.string.target_system_ui), onBack) {
        Issue(state.problem)
        val enabled = state.ready && state.config[Feature.ENABLED] && !state.busy
        val features = Feature.entries.filter { it.target == HookTarget.SYSTEM_UI }
        PreferenceGroup(features.size) { i ->
            val feature = features[i]
            FeaturePreference(feature, state.config[feature], enabled) { onChange(feature, it) }
        }
        PreferenceGroup(1) {
            PreferenceRow(stringResource(R.string.scope_label), stringResource(state.targetScopeStatus(HookTarget.SYSTEM_UI).labelResource))
        }
        if (state.ready && HookTarget.SYSTEM_UI in state.missingScopes) {
            Button(onClick = onRequestScope, enabled = !state.requestingScope) { Text(stringResource(R.string.request_scope)) }
        }
        if (HookTarget.SYSTEM_UI in state.pendingTargets) Text(pendingLabel(HookTarget.SYSTEM_UI, state.rootUnavailable))
    }
}
