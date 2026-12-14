package io.github.usltd.a2p.hooks

import com.highcapable.yukihookapi.annotation.xposed.YukiHookLibXposedEntry
import com.highcapable.yukihookapi.hook.xposed.YukiHookXposedModule
import com.highcapable.yukihookapi.hook.factory.configure
import com.highcapable.yukihookapi.hook.factory.encase
import io.github.usltd.a2p.BuildConfig
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.hooks.core.*
import io.github.usltd.a2p.hooks.settings.SettingsHost
import io.github.usltd.a2p.hooks.settings.homepage.HomepageHooks
import io.github.usltd.a2p.hooks.settings.aboutphone.AboutPhoneHooks
import io.github.usltd.a2p.hooks.settings.display.DisplayHooks
import io.github.usltd.a2p.hooks.systemui.volume.VolumeDialogHooks
import io.github.usltd.a2p.hooks.systemui.quicksettings.QuickSettingsHooks
import io.github.usltd.a2p.hooks.systemui.power.PowerMenuHooks

/** YukiHook handles entry generation and the libxposed runtime. */
@YukiHookLibXposedEntry(
    minApiVersion = 101,
    targetApiVersion = 102,
    scope = [BuildConfig.APPLICATION_ID],
    staticScope = false,
)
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
                if (config.activeFeatures(HookTarget.SETTINGS).isEmpty()) return@safe
                val settings = SettingsHost(loader)
                settings.classes.resolve("com.android.settings.deviceinfo.axion.AxionAboutFragment")
                val h = HomepageHooks(this, settings, config)
                if (config[Feature.HOME] && h.home()) {
                    if (config[Feature.ACCOUNT] && config.layout.groups.isEmpty()) h.account()
                    if (config[Feature.PERSONALIZE]) h.personalize()
                    if (config[Feature.ICONS]) h.icons()
                    if (config.layout != HomeLayout()) h.customHomepage()
                }
                if (config[Feature.ABOUT] || config[Feature.AVATAR] || config[Feature.DETAILS]) AboutPhoneHooks(this, settings, config).about()
                if (config[Feature.DISPLAY]) DisplayHooks(this, settings, config).display()
                log("Hook registration attempted; configuration snapshot loaded")
            }
        }
        loadApp(SYSTEM_UI_TARGET) {
            if (processName != SYSTEM_UI_TARGET || installed) return@loadApp
            installed = true
            safe("SystemUI initialize") {
                val p = preferences(PREFS)
                if (!p.isAvailable) return@safe
                val config = Config.read(p)
                val features = config.activeFeatures(HookTarget.SYSTEM_UI)
                if (features.isEmpty()) return@safe
                val loader = hostClassLoader ?: return@safe
                if (Feature.VOLUME in features) VolumeDialogHooks(this, loader).install()
                if (Feature.QS_SHADE in features) QuickSettingsHooks(this, loader).install()
                if (Feature.STANDARD_RESTART in features) PowerMenuHooks(this, loader).install()
            }
        }
    }
}
