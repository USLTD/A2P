package io.github.usltd.a2p.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.core.config.HomeRow
import io.github.usltd.a2p.core.config.HomepageGlyph
import io.github.usltd.a2p.core.config.RowStyle
import io.github.usltd.a2p.ui.theme.PreferenceShapes
import io.github.usltd.a2p.ui.theme.Spacing

@Composable
internal fun Glyph(@DrawableRes id: Int, description: String? = null, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(painterResource(id), description, modifier.size(24.dp), tint = tint)
}
@Composable
internal fun GlyphButton(@DrawableRes id: Int, description: String, enabled: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = modifier) { Glyph(id, description) }
}
@Composable
internal fun CategoryIcon(@DrawableRes id: Int, bg: Color? = null, fg: Color? = null) {
    val (defaultBg, defaultFg) = categoryColors(id)
    Box(Modifier.size(Spacing.Icon).clip(CircleShape).background(bg ?: defaultBg), contentAlignment = Alignment.Center) { Glyph(id, tint = fg ?: defaultFg) }
}
@Composable
private fun categoryColors(@DrawableRes id: Int): Pair<Color, Color> {
    val colors = MaterialTheme.colorScheme
    return when (id) {
        R.drawable.home, R.drawable.wifi, R.drawable.devices, R.drawable.power -> colors.primaryContainer to colors.onPrimaryContainer
        R.drawable.sun, R.drawable.sound, R.drawable.palette, R.drawable.wallpaper -> colors.tertiaryContainer to colors.onTertiaryContainer
        else -> colors.secondaryContainer to colors.onSecondaryContainer
    }
}
@Composable
internal fun SectionHeader(text: String) {
    Text(text, Modifier.padding(top = 8.dp, bottom = 4.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
}
@Composable
internal fun ToneCard(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.surfaceContainer, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier.fillMaxWidth(), shape = PreferenceShapes.Hero, color = color) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}
@Composable
internal fun PreferenceGroup(count: Int, row: @Composable (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.RowGap)) {
        repeat(count) { i ->
            Surface(Modifier.fillMaxWidth(), shape = PreferenceShapes.resolve(i, count), color = MaterialTheme.colorScheme.surfaceContainer) { row(i) }
        }
    }
}
@Composable
internal fun PreferenceRow(title: String, summary: String? = null, @DrawableRes icon: Int? = null, enabled: Boolean = true,
    modifier: Modifier = Modifier, end: @Composable RowScope.() -> Unit = {}) {
    val color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = .38f)
    Row(modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        icon?.let { CategoryIcon(it) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = color)
            if (!summary.isNullOrBlank()) Text(summary, style = MaterialTheme.typography.bodyMedium, color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else color)
        }
        end()
    }
}
@Composable
internal fun NavigationPreference(title: String, summary: String?, @DrawableRes icon: Int, enabled: Boolean = true, onClick: () -> Unit) {
    PreferenceRow(title, summary, icon, enabled, Modifier.clickable(enabled = enabled, onClick = onClick)) { Glyph(R.drawable.forward) }
}
@Composable
internal fun SwitchPreference(title: String, summary: String?, checked: Boolean, enabled: Boolean = true, @DrawableRes icon: Int? = null, onChange: (Boolean) -> Unit) {
    PreferenceRow(title, summary, icon, enabled, Modifier.toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)) {
        Switch(checked = checked, onCheckedChange = null, enabled = enabled, thumbContent = { Icon(painterResource(if (checked) R.drawable.check else R.drawable.close), null, Modifier.size(16.dp)) })
    }
}
@Composable
internal fun FeaturePreference(feature: Feature, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) =
    SwitchPreference(
        stringResource(feature.titleResource),
        if (feature.target == io.github.usltd.a2p.core.config.HookTarget.SYSTEM_UI) stringResource(R.string.experimental) else null,
        checked, enabled, onChange = onChange
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun Page(title: String, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {},
    bottom: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    val scroll = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(modifier = Modifier.nestedScroll(scroll.nestedScrollConnection), topBar = {
        LargeTopAppBar(title = { Text(title) }, navigationIcon = {
            if (onBack != null) GlyphButton(R.drawable.back, stringResource(R.string.action_back), onClick = onBack)
        }, actions = actions, scrollBehavior = scroll)
    }, bottomBar = bottom) { pad ->
        Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 680.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = Spacing.Page, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) { content(); Spacer(Modifier.height(16.dp)) }
        }
    }
}
@Composable
internal fun Issue(text: String) {
    if (text.isNotBlank()) ToneCard(color = MaterialTheme.colorScheme.errorContainer) {
        Text(text, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodyMedium)
    }
}
@DrawableRes
internal fun rowGlyph(key: String): Int = when (key.removePrefix("top_level_")) {
    "network" -> R.drawable.wifi; "connected_devices" -> R.drawable.devices
    "apps" -> R.drawable.apps; "notifications" -> R.drawable.bell; "sound" -> R.drawable.sound
    "priority_modes" -> R.drawable.mode; "communal" -> R.drawable.home; "display" -> R.drawable.sun
    "personalize" -> R.drawable.palette; "wallpaper" -> R.drawable.wallpaper
    "battery" -> R.drawable.battery; "storage" -> R.drawable.storage; "system" -> R.drawable.settings
    "about_device" -> R.drawable.info; "location" -> R.drawable.location; "accessibility" -> R.drawable.accessibility
    "accounts", "supervision" -> R.drawable.person; "support" -> R.drawable.info
    else -> R.drawable.shield
}
@DrawableRes
internal fun customGlyph(glyph: HomepageGlyph, @DrawableRes original: Int): Int = when (glyph) {
    HomepageGlyph.ORIGINAL -> original
    HomepageGlyph.NETWORK -> R.drawable.wifi
    HomepageGlyph.DEVICES -> R.drawable.devices
    HomepageGlyph.APPS -> R.drawable.apps
    HomepageGlyph.NOTIFICATIONS -> R.drawable.bell
    HomepageGlyph.SOUND -> R.drawable.sound
    HomepageGlyph.DISPLAY -> R.drawable.sun
    HomepageGlyph.WALLPAPER -> R.drawable.wallpaper
    HomepageGlyph.BATTERY -> R.drawable.battery
    HomepageGlyph.STORAGE -> R.drawable.storage
    HomepageGlyph.SYSTEM -> R.drawable.settings
    HomepageGlyph.INFO -> R.drawable.info
    HomepageGlyph.SECURITY -> R.drawable.shield
    HomepageGlyph.LOCATION -> R.drawable.location
    HomepageGlyph.ACCESSIBILITY -> R.drawable.accessibility
}
@Composable
internal fun RowIcon(row: HomeRow, style: RowStyle = RowStyle()) {
    val bg = remember(style.background) { RowStyle.parseColor(style.background)?.let { Color(it) } }
    val fg = remember(style.foreground) { RowStyle.parseColor(style.foreground)?.let { Color(it) } }
    val original = rowGlyph(row.key)
    val replacement = customGlyph(style.selectedGlyph ?: HomepageGlyph.ORIGINAL, original)
    val (originalBackground, _) = categoryColors(original)
    val (_, replacementForeground) = categoryColors(replacement)
    CategoryIcon(replacement, bg ?: originalBackground, fg ?: replacementForeground)
}
