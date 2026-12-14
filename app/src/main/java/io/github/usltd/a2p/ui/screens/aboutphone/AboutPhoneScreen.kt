package io.github.usltd.a2p.ui.screens.aboutphone

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@Composable
internal fun AboutPhoneScreen(state: DashboardUiState, onBack: () -> Unit, onChange: (Feature, Boolean) -> Unit) {
    val home = state.config[Feature.HOME]
    val native = home && state.config[Feature.ABOUT]
    val enabled = state.ready && state.config[Feature.ENABLED] && !state.busy && home
    Page(stringResource(R.string.about_phone_title), onBack) {
        Issue(state.problem)
        PreferenceGroup(1) {
            SwitchPreference(stringResource(R.string.feature_about), null, state.config[Feature.ABOUT],
                enabled, R.drawable.info) { onChange(Feature.ABOUT, it) }
        }
        if (!home) Text(stringResource(R.string.native_home_redirect), style = MaterialTheme.typography.bodySmall)
        SectionHeader(stringResource(R.string.preview_title))
        ToneCard {
            CategoryIcon(if (native) R.drawable.info else R.drawable.phone)
            Text(stringResource(if (native) R.string.about_phone_title else R.string.axion_overview), style = MaterialTheme.typography.headlineSmall)
        }
        val rows = if (native) listOf(R.string.device_name, R.string.diag_android, R.string.build_number, R.string.uptime_title, R.string.axion_overview)
            else listOf(R.string.rom_title, R.string.build_title, R.string.uptime_title)
        PreferenceGroup(rows.size) { i -> PreferenceRow(stringResource(rows[i])) }
    }
}
