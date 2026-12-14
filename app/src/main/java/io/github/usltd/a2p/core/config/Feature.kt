package io.github.usltd.a2p.core.config

import com.highcapable.yukihookapi.hook.xposed.preference.YukiHookPreferences

internal enum class Feature(
    val key: String,
    val title: String,
    val summary: String,
    val target: HookTarget? = HookTarget.SETTINGS,
    val default: Boolean = true,
) {
    ENABLED("enabled", "Enable A2P", "", target = null),
    HOME("homepage", "Native Expressive homepage", "Use Pixel layout"),
    ACCOUNT("account_order", "Google account at top", ""),
    PERSONALIZE("personalize", "Restore Personalize", "AxionOS customization"),
    ICONS("center_icons", "Center category icons", "40 dp backgrounds · 24 dp icons"),
    ABOUT("native_about", "Native About phone", "Keep AxionOS overview link"),
    AVATAR("hide_avatar", "Hide About phone avatar", ""),
    DETAILS("device_details", "Reorder device details", "Build number and uptime"),
    DISPLAY("display_saver", "Screen saver under Appearance", ""),
    VOLUME("native_volume", "Native volume dialog", "Experimental", HookTarget.SYSTEM_UI, false),
    QS_SHADE("native_qs_shade", "Native Quick Settings & shade", "Experimental", HookTarget.SYSTEM_UI, false),
    STANDARD_RESTART("standard_restart", "Standard restart menu", "Experimental", HookTarget.SYSTEM_UI, false);

    fun read(preferences: YukiHookPreferences) = preferences.getBoolean(key, default)
}
