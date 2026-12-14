package io.github.usltd.a2p.hooks.settings.display

import com.highcapable.yukihookapi.hook.param.PackageParam
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.hooks.core.*
import io.github.usltd.a2p.hooks.settings.SettingsHost

internal class DisplayHooks(host: PackageParam, members: SettingsHost, cfg: Config) : SettingsHookContext(host, members, cfg) {
    fun display() = safe("Display setup") {
        onCreate(cls("com.android.settings.DisplaySettings"), "Display grouping") action@ { f ->
            val s = screen(f); val appearance = row(s, "category_key_appearance") ?: return@action
            val other = row(s, "category_other") ?: return@action
            if (!group.isInstance(appearance) || !group.isInstance(other)) return@action
            val count = members.getPreferenceCount.invoke(appearance) as Int
            val child = members.getPreference
            val max = (0 until count).maxOfOrNull { order(child.invoke(appearance, it)!!) } ?: -1
            if (max < Int.MAX_VALUE - 1) move(s, "screensaver", other, appearance, max + 1)
        }
    }

}
