package io.github.usltd.a2p.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.ui.screens.dashboard.TargetScopeStatus

@get:StringRes
internal val Feature.titleResource: Int
    get() = when (this) {
        Feature.ENABLED -> R.string.feature_enabled
        Feature.HOME -> R.string.feature_home
        Feature.ACCOUNT -> R.string.feature_account
        Feature.PERSONALIZE -> R.string.feature_personalize
        Feature.ICONS -> R.string.feature_icons
        Feature.ABOUT -> R.string.feature_about
        Feature.AVATAR -> R.string.feature_avatar
        Feature.DETAILS -> R.string.feature_details
        Feature.DISPLAY -> R.string.feature_display
        Feature.VOLUME -> R.string.feature_volume
        Feature.QS_SHADE -> R.string.feature_qs
    }

@get:StringRes
internal val HookTarget.labelResource: Int
    get() = when (this) {
        HookTarget.SETTINGS -> R.string.target_settings
        HookTarget.SYSTEM_UI -> R.string.target_system_ui
    }

@get:StringRes
internal val TargetScopeStatus.labelResource: Int
    get() = when (this) {
        TargetScopeStatus.UNKNOWN -> R.string.scope_unknown
        TargetScopeStatus.REQUIRED -> R.string.scope_required
        TargetScopeStatus.GRANTED -> R.string.scope_granted
        TargetScopeStatus.UNUSED -> R.string.scope_unused
        TargetScopeStatus.NOT_REQUESTED -> R.string.scope_not_requested
    }

@Composable
internal fun targetLabel(target: HookTarget) = stringResource(target.labelResource)

@Composable
internal fun pendingLabel(target: HookTarget, rootUnavailable: Boolean): String =
    if (target == HookTarget.SYSTEM_UI && rootUnavailable) stringResource(R.string.pending_reboot)
    else stringResource(R.string.pending_target_restart, targetLabel(target))

