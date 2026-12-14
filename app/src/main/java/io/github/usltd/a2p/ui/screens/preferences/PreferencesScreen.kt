package io.github.usltd.a2p.ui.screens.preferences

import android.content.Intent
import com.google.android.gms.oss.licenses.v2.OssLicensesMenuActivity
import io.github.usltd.a2p.ui.theme.LightColors
import io.github.usltd.a2p.ui.theme.DarkColors
import io.github.usltd.a2p.ui.theme.A2PTypography
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import io.github.usltd.a2p.BuildConfig
import androidx.compose.ui.res.stringResource
import io.github.usltd.a2p.R
import io.github.usltd.a2p.data.preferences.*
import io.github.usltd.a2p.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PreferencesScreen(appearance: AppearanceSettings, onBack: () -> Unit, onChange: (AppearanceSettings) -> Unit) {
    val context = LocalContext.current
    Page(stringResource(R.string.prefs_title), onBack) {
        SectionHeader(stringResource(R.string.appearance_title))
        ToneCard {
            Text(stringResource(R.string.theme_title), style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                ThemeMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(selected = appearance.theme == mode, onClick = { onChange(appearance.copy(theme = mode)) }, shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size)) { Text(stringResource(when (mode) {
                    ThemeMode.SYSTEM -> R.string.theme_system
                    ThemeMode.LIGHT -> R.string.theme_light
                    ThemeMode.DARK -> R.string.theme_dark
                })) }
                }
            }
            SwitchPreference(stringResource(R.string.dynamic_colors), stringResource(R.string.wallpaper_colors), appearance.dynamicColor) { onChange(appearance.copy(dynamicColor = it)) }
        }
        SectionHeader(stringResource(R.string.about_title))
        PreferenceGroup(4) { i -> when(i) {
            0 -> PreferenceRow(stringResource(R.string.version_title), "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            1 -> PreferenceRow(stringResource(R.string.developer_title), "USLTD")
            2 -> NavigationPreference(stringResource(R.string.github_title), null, R.drawable.external) { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/USLTD/A2P"))) }
            else -> NavigationPreference(stringResource(R.string.licenses_title), null, R.drawable.info) {
                val light = if (appearance.dynamicColor) dynamicLightColorScheme(context) else LightColors
                val dark = if (appearance.dynamicColor) dynamicDarkColorScheme(context) else DarkColors
                OssLicensesMenuActivity.setTheme(
                    if (appearance.theme == ThemeMode.DARK) dark else light,
                    if (appearance.theme == ThemeMode.LIGHT) light else dark,
                    A2PTypography
                )
                context.startActivity(Intent(context, OssLicensesMenuActivity::class.java))
            }
        } }
    }
}
