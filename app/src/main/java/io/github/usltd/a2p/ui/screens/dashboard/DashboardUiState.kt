package io.github.usltd.a2p.ui.screens.dashboard

import io.github.usltd.a2p.core.config.Config
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.data.root.RestartResult

internal enum class TargetScopeStatus { UNKNOWN, REQUIRED, GRANTED, UNUSED, NOT_REQUESTED }

internal data class DashboardUiState(
    val service: Boolean = false,
    val moduleActive: Boolean? = null,
    val selfScopeGranted: Boolean? = null,
    val grantedScopes: Set<HookTarget> = emptySet(),
    val scopeAvailable: Boolean = false,
    val requestingScope: Boolean = false,
    val requestingCoreScope: Boolean = false,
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
    val coreScopeMissing: Boolean get() = service && moduleActive == true && scopeAvailable && selfScopeGranted == false
    val scopeRequestInProgress: Boolean get() = requestingScope || requestingCoreScope
    val missingScopes: Set<HookTarget>
        get() = if (scopeAvailable && preferencesAvailable) config.requiredTargets - grantedScopes else emptySet()

    fun targetScopeStatus(target: HookTarget): TargetScopeStatus = when {
        !scopeAvailable || !preferencesAvailable -> TargetScopeStatus.UNKNOWN
        target in grantedScopes && target in config.requiredTargets -> TargetScopeStatus.GRANTED
        target in grantedScopes -> TargetScopeStatus.UNUSED
        target in config.requiredTargets -> TargetScopeStatus.REQUIRED
        else -> TargetScopeStatus.NOT_REQUESTED
    }
}
