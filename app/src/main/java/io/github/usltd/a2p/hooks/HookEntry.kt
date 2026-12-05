package io.github.usltd.a2p.hooks

import com.highcapable.yukihookapi.annotation.xposed.YukiHookLibXposedEntry
import com.highcapable.yukihookapi.hook.xposed.YukiHookXposedModule
import com.highcapable.yukihookapi.hook.factory.configure
import com.highcapable.yukihookapi.hook.factory.encase
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.hooks.core.*
import io.github.usltd.a2p.hooks.settings.homepage.HomepageHooks
import io.github.usltd.a2p.hooks.settings.aboutphone.AboutPhoneHooks
import io.github.usltd.a2p.hooks.settings.display.DisplayHooks

/** YukiHook handles entry generation and the libxposed runtime. */
@YukiHookLibXposedEntry(minApiVersion = 101, targetApiVersion = 102,
    scope = [TARGET], staticScope = true)
object HookEntry : YukiHookXposedModule {
    private var installed = false
    override fun onInit() = configure {
        debug = false
        dataChannel = false
        logging { tag = "A2P" }
    }
    override fun onHook() = encase {
        loadApp(TARGET) {
            if (processName != TARGET || installed) return@loadApp
            installed = true
            safe("initialize") {
                val p = preferences(PREFS)
                if (!p.isAvailable) {
                    log("Shared preferences unavailable; no hooks installed")
                    return@safe
                }
                val config = Config.read(p)
                if (!config[Feature.ENABLED]) return@safe
                val loader = hostClassLoader ?: error("Settings class loader unavailable")
                val h = HomepageHooks(this, loader, config)
                if (config[Feature.HOME] && h.home()) {
                    if (config[Feature.ACCOUNT] && config.layout.groups.isEmpty()) h.account()
                    if (config[Feature.PERSONALIZE]) h.personalize()
                    if (config[Feature.ICONS]) h.icons()
                    if (config.layout != HomeLayout()) h.customHomepage()
                }
                if (config[Feature.ABOUT] || config[Feature.AVATAR] || config[Feature.DETAILS]) AboutPhoneHooks(this, loader, config).about()
                if (config[Feature.DISPLAY]) DisplayHooks(this, loader, config).display()
                log("Hook registration attempted; configuration snapshot loaded")
            }
        }
    }
}
