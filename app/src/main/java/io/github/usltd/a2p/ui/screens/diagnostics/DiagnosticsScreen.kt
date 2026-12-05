package io.github.usltd.a2p.ui.screens.diagnostics

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import io.github.usltd.a2p.BuildConfig
import io.github.usltd.a2p.R
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@Composable
internal fun DiagnosticsScreen(state: DashboardUiState, onBack: () -> Unit, refresh: () -> Unit, requestScope: () -> Unit) {
    val context = LocalContext.current
    val details = listOf(
        "Xposed framework" to state.framework,
        "API version" to (state.apiVersion?.toString() ?: "Unavailable"),
        "Framework service" to if (state.service) "Connected" else "Unavailable",
        "Settings scope" to if (state.scope) "Granted" else "Missing",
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
            Text(if (state.service) "Hook status: unverified" else "Enable A2P and select Settings in your Xposed manager.")
            if (state.service && !state.scope) Button(onClick = requestScope) { Text("Request Settings scope") }
            FilledTonalButton(onClick = refresh) { Text("Refresh status") }
            OutlinedButton(onClick = { copyText(context, "A2P diagnostics", details.joinToString("\n") { "${it.first}: ${it.second}" }) }) { Text("Copy diagnostics") }
        }
        Issue(state.problem)
        SectionHeader("Environment")
        PreferenceGroup(details.size) { i -> PreferenceRow(details[i].first, details[i].second) }
    }
}
