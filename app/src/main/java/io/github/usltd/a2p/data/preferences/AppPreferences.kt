package io.github.usltd.a2p.data.preferences

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

internal enum class ThemeMode { SYSTEM, LIGHT, DARK }
internal data class AppearanceSettings(val theme: ThemeMode = ThemeMode.SYSTEM, val dynamicColor: Boolean = true)

@Singleton
internal class AppPreferences @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("a2p_app_ui", Context.MODE_PRIVATE)
    private val mutableAppearance = MutableStateFlow(AppearanceSettings(
        runCatching { ThemeMode.valueOf(prefs.getString("theme", "SYSTEM") ?: "SYSTEM") }.getOrDefault(ThemeMode.SYSTEM),
        prefs.getBoolean("dynamic", true)
    ))
    val appearance = mutableAppearance.asStateFlow()
    fun updateAppearance(value: AppearanceSettings) {
        prefs.edit {
            putString("theme", value.theme.name).putBoolean(
                "dynamic",
                value.dynamicColor
            )
        }
        mutableAppearance.value = value
    }
    fun pending() = prefs.getBoolean("pending_restart", false)
    fun setPending(value: Boolean) { prefs.edit { putBoolean("pending_restart", value) } }
}
