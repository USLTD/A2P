package io.github.usltd.a2p.core.config

import com.highcapable.yukihookapi.hook.xposed.preference.YukiHookPreferences

/** Only restoration options. Implementation fixes are not user settings. */
internal enum class Feature(
    val key: String,
    val target: HookTarget? = HookTarget.SETTINGS,
    val default: Boolean = true,
) {
    ENABLED("enabled", target = null),
    HOME("homepage"),
    PERSONALIZE("personalize"),
    ABOUT("native_about"),
    DISPLAY("display_saver"),
    VOLUME("native_volume", HookTarget.SYSTEM_UI, false),
    QS_SHADE("native_qs_shade", HookTarget.SYSTEM_UI, false),
    NATIVE_CHIPS("native_activity_chips", HookTarget.SYSTEM_UI, false);

    fun read(preferences: YukiHookPreferences) = preferences.getBoolean(key, default)
}
