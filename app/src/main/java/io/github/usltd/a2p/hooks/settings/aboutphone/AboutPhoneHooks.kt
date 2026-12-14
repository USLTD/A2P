package io.github.usltd.a2p.hooks.settings.aboutphone

import com.highcapable.yukihookapi.hook.param.PackageParam
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.hooks.core.*
import io.github.usltd.a2p.hooks.settings.SettingsHost

internal class AboutPhoneHooks(host: PackageParam, members: SettingsHost, cfg: Config) : SettingsHookContext(host, members, cfg) {
    fun about() = safe("About setup") {
        val dc = cls(details); cls(dash)
        onCreate(dc, "About layout") action@ { f ->
            val s = screen(f)
            val device = row(s, "device_detail_category") ?: return@action
            val identifiers = row(s, "device_identifiers_category") ?: return@action
            if (!group.isInstance(device) || !group.isInstance(identifiers)) return@action
            if (cfg[Feature.ABOUT] && cfg[Feature.HOME] && row(s, dashKey) == null) {
                val p = members.preferenceConstructor.newInstance(ctx(device))
                setKey(p, dashKey); title(p, "AxionOS device overview"); summary(p, "ROM information and hardware specifications")
                setFragment(p, dash); setOrder(p, 46); check(add(device, p))
            }
            if (cfg[Feature.DETAILS]) { move(s, "build_number", identifiers, device, 44); move(s, "up_time", identifiers, device, 45) }
            if (cfg[Feature.AVATAR]) hideAvatar(s)
        }
        if (cfg[Feature.AVATAR]) after(dc.getDeclaredMethod("onStart"), "About header") { f, _ -> hideAvatar(screen(f)) }
        if (cfg[Feature.ABOUT] && cfg[Feature.HOME]) onCreate(top, "About redirect") action@ { f ->
            val a = row(screen(f), "top_level_about_device") ?: return@action
            if (pref.isInstance(a) && members.getFragment.invoke(a) == dash) setFragment(a, details)
        }
    }
    private fun hideAvatar(s: Any) { row(s, "my_device_info_header")?.let { members.setVisible.invoke(it, false) } }

}
