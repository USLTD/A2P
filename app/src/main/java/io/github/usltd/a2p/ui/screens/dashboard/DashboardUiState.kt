package io.github.usltd.a2p.ui.screens.dashboard

import io.github.usltd.a2p.core.config.Config
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.data.root.RestartResult

internal data class DashboardUiState(
    val service: Boolean = false,
    val moduleActive: Boolean? = null,
    val selfScopeGranted: Boolean? = null,
    val grantedScopes: Set<HookTarget> = emptySet(),
    val scopeAvailable: Boolean = false,
    val requestingScope: Boolean = false,
    val framework: String = "Waiting for Xposed service",
    val problem: String = "",
    val pendingTargets: Set<HookTarget> = emptySet(),
    val ready: Boolean = false,
    val config: Config = Config(emptyMap()),
    val apiVersion: Int? = null,
    val preferencesAvailable: Boolean = false,
    val busy: Boolean = false,
    val restartResult: RestartResult? = null,
    val restartTarget: HookTarget? = null,
    val rootUnavailable: Boolean = false,
    val message: String = "",
) {
    val scope: Boolean get() = HookTarget.SETTINGS in grantedScopes
    val changed: Boolean get() = pendingTargets.isNotEmpty()
    val missingScopes: Set<HookTarget> get() = config.requiredTargets - grantedScopes
}
