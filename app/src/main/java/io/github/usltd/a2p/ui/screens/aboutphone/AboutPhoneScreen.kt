package io.github.usltd.a2p.ui.screens.aboutphone

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.ui.components.CategoryIcon
import io.github.usltd.a2p.ui.components.FeaturePreference
import io.github.usltd.a2p.ui.components.Issue
import io.github.usltd.a2p.ui.components.Page
import io.github.usltd.a2p.ui.components.PreferenceGroup
import io.github.usltd.a2p.ui.components.SectionHeader
import io.github.usltd.a2p.ui.screens.dashboard.DashboardUiState

@Composable
internal fun AboutPhoneScreen(state: DashboardUiState, onBack: () -> Unit, onChange: (Feature, Boolean) -> Unit) {
    val enabled = state.ready && state.config[Feature.ENABLED] && !state.busy
    Page("About phone", onBack) {
        SectionHeader("Preview")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ComparisonCard("AxionOS overview", listOf("ROM", "Build", "Uptime"), Modifier.weight(1f))
            ComparisonCard("Pixel native", listOf("AxionOS overview", "Device name", "Android version", "Build number", "Uptime"), Modifier.weight(1f), state.config[Feature.ABOUT])
        }
        Issue(state.problem)
        val features = listOf(Feature.ABOUT, Feature.AVATAR, Feature.DETAILS)
        PreferenceGroup(features.size) { i -> val f = features[i]; FeaturePreference(f, state.config[f], enabled && (f != Feature.ABOUT || state.config[Feature.HOME])) { onChange(f, it) } }
        if (!state.config[Feature.HOME]) Text("Native homepage required for redirect", style = MaterialTheme.typography.bodySmall)
    }
}
@Composable
private fun ComparisonCard(title: String, lines: List<String>, modifier: Modifier, selected: Boolean = false) {
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CategoryIcon(if (selected) R.drawable.info else R.drawable.person)
            Text(title, style = MaterialTheme.typography.titleSmall)
            lines.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
