package io.github.usltd.a2p.ui.screens.diagnostics

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import io.github.usltd.a2p.BuildConfig
import androidx.compose.ui.res.stringResource
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@Composable
internal fun DiagnosticsScreen(state: DashboardUiState, onBack: () -> Unit, refresh: () -> Unit, requestScope: () -> Unit, requestCoreScope: () -> Unit) {
    val context = LocalContext.current
    val copyLabel = stringResource(R.string.diagnostics_title)
    val details = listOf(
        stringResource(R.string.diag_framework) to state.framework,
        stringResource(R.string.diag_api) to (state.apiVersion?.toString() ?: stringResource(R.string.status_unavailable)),
        stringResource(R.string.diag_service) to if (state.service) stringResource(R.string.status_connected) else stringResource(R.string.status_unavailable),
        stringResource(R.string.diag_module) to when (state.moduleActive) { true -> stringResource(R.string.status_active); false -> stringResource(R.string.status_inactive); null -> stringResource(R.string.scope_unknown) },
        stringResource(R.string.diag_self) to when (state.selfScopeGranted) { true -> stringResource(R.string.scope_granted); false -> stringResource(R.string.scope_not_listed); null -> stringResource(R.string.scope_unknown) },
        stringResource(R.string.settings_scope) to stringResource(state.targetScopeStatus(HookTarget.SETTINGS).labelResource),
        stringResource(R.string.system_ui_scope) to stringResource(state.targetScopeStatus(HookTarget.SYSTEM_UI).labelResource),
        stringResource(R.string.diag_config) to if (state.preferencesAvailable) stringResource(R.string.status_available) else stringResource(R.string.status_unavailable),
        stringResource(R.string.diag_android) to "${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
        stringResource(R.string.diag_device) to Build.DEVICE,
        stringResource(R.string.diag_app_version) to "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
        stringResource(R.string.diag_yukihook) to BuildConfig.YUKIHOOK_VERSION
    )
    Page(stringResource(R.string.diagnostics_title), onBack, actions = { GlyphButton(R.drawable.refresh, stringResource(R.string.refresh_status), onClick = refresh) }) {
        ToneCard(color = if (state.ready) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh) {
            CategoryIcon(if (state.ready) R.drawable.check else R.drawable.warning)
            Text(if (state.service) stringResource(R.string.framework_connected) else stringResource(R.string.diag_framework_unavailable), style = MaterialTheme.typography.headlineMedium)
            Text(if (state.moduleActive == true) stringResource(R.string.hooks_unverified) else stringResource(R.string.enable_in_manager))
            if (state.ready && state.missingScopes.isNotEmpty()) Button(
                onClick = requestScope, enabled = state.scopeAvailable && !state.scopeRequestInProgress && !state.busy
            ) { Text(if (state.requestingScope) stringResource(R.string.requesting_scope) else stringResource(R.string.request_scope)) }
            if (state.coreScopeMissing) {
                Text(stringResource(R.string.core_scope_missing), style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = requestCoreScope, enabled = !state.scopeRequestInProgress && !state.busy) {
                    Text(stringResource(if (state.requestingCoreScope) R.string.requesting_scope else R.string.request_core_scope))
                }
            }
            FilledTonalButton(onClick = refresh) { Text(stringResource(R.string.refresh_status)) }
            OutlinedButton(onClick = { copyText(context, copyLabel, details.joinToString("\n") { "${it.first}: ${it.second}" }) }) { Text(stringResource(R.string.copy_diagnostics)) }
        }
        Issue(state.problem)
        SectionHeader(stringResource(R.string.environment_title))
        PreferenceGroup(details.size) { i -> PreferenceRow(details[i].first, details[i].second) }
    }
}
