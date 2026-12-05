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
import io.github.usltd.a2p.R
import io.github.usltd.a2p.data.preferences.*
import io.github.usltd.a2p.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PreferencesScreen(appearance: AppearanceSettings, onBack: () -> Unit, onChange: (AppearanceSettings) -> Unit) {
    val context = LocalContext.current
    Page("Preferences", onBack) {
        SectionHeader("Appearance")
        ToneCard {
            Text("Theme", style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                ThemeMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(selected = appearance.theme == mode, onClick = { onChange(appearance.copy(theme = mode)) }, shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size)) { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                }
            }
            SwitchPreference("Dynamic colors", "Wallpaper colors", appearance.dynamicColor) { onChange(appearance.copy(dynamicColor = it)) }
        }
        SectionHeader("About")
        PreferenceGroup(4) { i -> when(i) {
            0 -> PreferenceRow("Version", "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            1 -> PreferenceRow("Developer", "USLTD")
            2 -> NavigationPreference("GitHub", null, R.drawable.external) { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/USLTD/A2P"))) }
            else -> NavigationPreference("Open source licenses", null, R.drawable.info) {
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
