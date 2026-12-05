package io.github.usltd.a2p.core.config

import com.highcapable.yukihookapi.hook.xposed.preference.YukiHookPreferences

internal enum class Feature(val key: String, val title: String, val summary: String) {
    ENABLED("enabled", "Enable A2P", "Master switch for all modifications"),
    HOME("homepage", "Native Expressive homepage", "Replace Axion's Compose homepage with the existing preference layout"),
    ACCOUNT("account_order", "Google account at top", "Move the existing account group above connectivity"),
    PERSONALIZE("personalize", "Restore Personalize", "Keep the original Axion customization page accessible"),
    ICONS("center_icons", "Center category icons", "40 dp circles with centered 24 dp glyphs"),
    ABOUT("native_about", "Native About phone", "Open the details page directly; keep the AxionOS overview link"),
    AVATAR("hide_avatar", "Hide About phone avatar", "Hide the large user header"),
    DETAILS("device_details", "Reorder device details", "Move Build number and Uptime to Device details"),
    DISPLAY("display_saver", "Screen saver under Appearance", "Move the existing Display preference without changing its behavior");

    val default get() = true
    fun read(preferences: YukiHookPreferences) = preferences.getBoolean(key, default)
}
