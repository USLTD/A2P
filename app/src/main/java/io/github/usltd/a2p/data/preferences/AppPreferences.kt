package io.github.usltd.a2p.data.preferences

import android.content.Context
import android.provider.Settings
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.core.config.RestartPlan
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

internal enum class ThemeMode { SYSTEM, LIGHT, DARK }
internal data class AppearanceSettings(val theme: ThemeMode = ThemeMode.SYSTEM, val dynamicColor: Boolean = true)

@Singleton
internal class AppPreferences @Inject constructor(@ApplicationContext private val context: Context) {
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
    fun bootCount(): Int? = runCatching {
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)
            .takeIf { it >= 0 }
    }.getOrNull()

    fun restartPlan(): RestartPlan? = prefs.getString("restart_plan_v1", null)?.let { raw ->
        runCatching { Json.decodeFromString(RestartPlan.serializer(), raw) }.getOrNull()?.takeIf { it.valid() }
    }

    fun saveRestartPlan(plan: RestartPlan) {
        check(plan.valid())
        prefs.edit {
            putString("restart_plan_v1", Json.encodeToString(RestartPlan.serializer(), plan))
            putStringSet("pending_targets", plan.pendingTargets.mapTo(linkedSetOf()) { it.packageName })
            if (plan.bootCount != null) putInt("pending_boot", plan.bootCount) else remove("pending_boot")
            remove("pending_restart")
        }
    }

    fun pendingTargets(): Set<HookTarget> {
        restartPlan()?.let { return it.afterBoot(bootCount()).pendingTargets }
        val targets = if (prefs.contains("pending_targets")) {
            HookTarget.fromPackages(prefs.getStringSet("pending_targets", emptySet()).orEmpty())
        } else if (prefs.getBoolean("pending_restart", false)) setOf(HookTarget.SETTINGS)
        else emptySet()
        val current = bootCount()
        val previous = prefs.getInt("pending_boot", -1)
        if (current != null && previous >= 0 && current > previous) {
            setPendingTargets(emptySet())
            return emptySet()
        }
        // Migrate old pending state without pretending that a reboot has occurred.
        if (current != null && previous < 0 && targets.isNotEmpty()) setPendingTargets(targets)
        return targets
    }

    fun setPendingTargets(targets: Set<HookTarget>) {
        val boot = bootCount()
        prefs.edit {
            putStringSet("pending_targets", targets.mapTo(linkedSetOf()) { it.packageName })
            if (boot != null) putInt("pending_boot", boot) else remove("pending_boot")
            remove("pending_restart")
        }
    }

    fun restorationMigrationComplete(): Boolean = prefs.getBoolean("restoration_only_v2", false)
    fun completeRestorationMigration() { prefs.edit { putBoolean("restoration_only_v2", true) } }

    fun knownScopes(): Set<HookTarget>? =
        if (prefs.contains("known_scopes")) HookTarget.fromPackages(prefs.getStringSet("known_scopes", emptySet()).orEmpty())
        else null

    fun setKnownScopes(targets: Set<HookTarget>) {
        prefs.edit { putStringSet("known_scopes", targets.mapTo(linkedSetOf()) { it.packageName }) }
    }
}
