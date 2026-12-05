package io.github.usltd.a2p.core.config

import com.highcapable.yukihookapi.hook.xposed.preference.YukiHookPreferences

internal enum class Feature(val key: String, val title: String, val summary: String) {
    ENABLED("enabled", "Enable A2P", ""),
    HOME("homepage", "Native Expressive homepage", "Use Pixel layout"),
    ACCOUNT("account_order", "Google account at top", ""),
    PERSONALIZE("personalize", "Restore Personalize", "AxionOS customization"),
    ICONS("center_icons", "Center category icons", "40 dp backgrounds · 24 dp icons"),
    ABOUT("native_about", "Native About phone", "Keep AxionOS overview link"),
    AVATAR("hide_avatar", "Hide About phone avatar", ""),
    DETAILS("device_details", "Reorder device details", "Build number and uptime"),
    DISPLAY("display_saver", "Screen saver under Appearance", "");

    val default get() = true
    fun read(preferences: YukiHookPreferences) = preferences.getBoolean(key, default)
}
