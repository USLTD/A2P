package io.github.usltd.a2p.ui.screens.diagnostics

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import io.github.usltd.a2p.BuildConfig
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@Composable
internal fun DiagnosticsScreen(state: DashboardUiState, onBack: () -> Unit, refresh: () -> Unit, requestScope: () -> Unit) {
    val context = LocalContext.current
    val details = listOf(
        "Xposed framework" to state.framework,
        "API version" to (state.apiVersion?.toString() ?: "Unavailable"),
        "Framework service" to if (state.service) "Connected" else "Unavailable",
        "Module" to when (state.moduleActive) { true -> "Active"; false -> "Inactive"; null -> "Unknown" },
        "A2P scope" to when (state.selfScopeGranted) { true -> "Granted"; false -> "Not listed"; null -> "Unknown" },
        "Settings scope" to scopeLabel(state, HookTarget.SETTINGS),
        "System UI scope" to scopeLabel(state, HookTarget.SYSTEM_UI),
        "Configuration" to if (state.preferencesAvailable) "Available" else "Unavailable",
        "Android version" to "${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})",
        "Device codename" to Build.DEVICE,
        "Application version" to "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
        "YukiHook" to BuildConfig.YUKIHOOK_VERSION
    )
    Page("Diagnostics", onBack, actions = { GlyphButton(R.drawable.refresh, "Refresh status", onClick = refresh) }) {
        ToneCard(color = if (state.ready) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh) {
            CategoryIcon(if (state.ready) R.drawable.check else R.drawable.warning)
            Text(if (state.service) "Framework connected" else "Framework unavailable", style = MaterialTheme.typography.headlineMedium)
            Text(if (state.moduleActive == true) "Host hooks unverified" else "Enable A2P in your Xposed manager.")
            if (state.ready && state.missingScopes.isNotEmpty()) Button(
                onClick = requestScope, enabled = state.scopeAvailable && !state.requestingScope
            ) { Text(if (state.requestingScope) "Requesting…" else "Request scope") }
            FilledTonalButton(onClick = refresh) { Text("Refresh status") }
            OutlinedButton(onClick = { copyText(context, "A2P diagnostics", details.joinToString("\n") { "${it.first}: ${it.second}" }) }) { Text("Copy diagnostics") }
        }
        Issue(state.problem)
        SectionHeader("Environment")
        PreferenceGroup(details.size) { i -> PreferenceRow(details[i].first, details[i].second) }
    }
}

private fun scopeLabel(state: DashboardUiState, target: HookTarget): String = when {
    !state.scopeAvailable -> "Unavailable"
    target in state.grantedScopes -> "Granted"
    target in state.config.requiredTargets -> "Required"
    else -> "Not requested"
}
