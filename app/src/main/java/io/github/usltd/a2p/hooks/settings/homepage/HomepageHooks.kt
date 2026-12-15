package io.github.usltd.a2p.hooks.settings.homepage

import android.content.Context
import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import android.widget.ImageView
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.param.PackageParam
import io.github.usltd.a2p.core.config.Config
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.hooks.settings.SettingsHost
import io.github.usltd.a2p.hooks.core.SettingsHookContext
import io.github.usltd.a2p.hooks.core.safe
import kotlin.math.roundToInt

internal class HomepageHooks(host: PackageParam, members: SettingsHost, cfg: Config) : SettingsHookContext(host, members, cfg) {
    fun home(): Boolean = safe("homepage setup") {
        val activity = cls("com.android.settings.homepage.SettingsHomepageActivity")
        val companion = cls("com.android.settings.homepage.ComposeHomepageController\$Companion")
        val controller = cls("com.android.settings.homepage.ComposeHomepageController")
        val f = activity.getDeclaredField("mUseComposeHomepage").apply { isAccessible = true }
        val methods = listOf(companion, controller).map { it.getDeclaredMethod("isComposeHomepageEnabled") }
        check(f.type == bool && methods.all { it.returnType == bool })
        val ctor = activity.getDeclaredConstructor()
        // Validate every member first. Roll back registrations on partial failure.
        val handles = mutableListOf<YukiHookCreator.ChainMemberHooker.Handle>()
        try {
            methods.forEach { handles.add(with(host) { it.intercept { false } }) }
            handles.add(after(ctor, "homepage constructor") { instance, _ -> f.setBoolean(instance, false) })
        } catch (t: Throwable) { handles.forEach { runCatching { it.remove() } }; throw t }
    }
    /** Restore Pixel's fixed account placement and optionally keep access to Axion features. */
    fun restore() = safe("homepage restoration setup") {
        onCreate(top, "homepage restoration") { f ->
            if (cfg[Feature.PERSONALIZE]) safe("Personalize") { personalize(f) }
            safe("Pixel account placement") {
                val account = find(f, "top_level_account_category")
                val network = find(f, "top_level_connectivity_category")
                if (account != null && network != null && group.isInstance(account) &&
                    group.isInstance(network) && order(account) == -90 && order(network) == -130) setOrder(account, -140)
            }
        }
    }

    private fun personalize(f: Any) {
        val fragment = "com.android.settings.personalize.PersonalizeFragment"
        cls(fragment)
        val hp = cls("com.android.settings.widget.HomepagePreference")
        val key = "personalize"
        val existing = find(f, "a2p_personalize")
        if (find(f, key) != null) return
        if (existing != null && pref.isInstance(existing)) {
            setKey(existing, key)
            return
        }
        val cat = find(f, "top_level_personalize_category") ?: return
        val display = find(f, "top_level_display") ?: return
        if (!group.isInstance(cat) || !pref.isInstance(display) || parent(display) !== cat) return
        val c = ctx(cat)
        val resources = c.resources
        val titleId = members.resources.string(resources, "axion_hub_title")
        if (titleId == 0) return
        val p = hp.getConstructor(Context::class.java).newInstance(c)
        setKey(p, key); title(p, c.getText(titleId)); summary(p, "Customize your device")
        if (order(display) == Int.MAX_VALUE) return
        setOrder(p, order(display) + 1); setFragment(p, fragment)
        val base = members.resources.drawable(resources, "ic_homepage_wallpaper")
        val glyph = members.resources.drawable(resources, "ic_dashboard")
        val tint = members.resources.color(resources, "homepage_wallpaper_foreground")
        if (base != 0) {
            val d = c.getDrawable(base)?.mutate()
            if (d is LayerDrawable && glyph != 0 && tint != 0 && d.numberOfLayers >= 2) {
                c.getDrawable(glyph)?.mutate()?.let { it.setTint(c.getColor(tint)); d.setDrawable(1, it) }
            }
            if (d != null) members.setIcon.invoke(p, d)
        }
        check(add(cat, p))
    }

    fun icons() = safe("icon setup") {
        val helper = cls("com.android.settings.widget.HomepagePreferenceLayoutHelper")
        val holder = cls("androidx.preference.PreferenceViewHolder")
        val shape = members.adaptiveShape
        val findView = holder.getMethod("findViewById", int)
        after(helper.getDeclaredMethod("onBindViewHolder", holder), "icon centering") action@ { _, args ->
            val image = findView.invoke(args[0], android.R.id.icon) as? ImageView ?: return@action
            val original = image.drawable as? LayerDrawable ?: return@action
            if (original.numberOfLayers != 2 || !shape.isInstance(original.getDrawable(0))) return@action
            val density = image.resources.displayMetrics.density
            val backgroundSize = (40 * density).roundToInt()
            val foregroundSize = (24 * density).roundToInt()
            if (hasGeometry(original, 0, backgroundSize) && hasGeometry(original, 1, foregroundSize)) return@action
            val d = original.mutate() as LayerDrawable
            for (i in 0..1) {
                val size = if (i == 0) backgroundSize else foregroundSize
                d.setLayerInset(i, 0, 0, 0, 0); d.setLayerInsetRelative(i, 0, 0, 0, 0)
                d.setLayerSize(i, size, size); d.setLayerGravity(i, Gravity.CENTER)
            }
            image.setImageDrawable(null); image.setImageDrawable(d); image.requestLayout()
        }
    }


    private fun hasGeometry(drawable: LayerDrawable, index: Int, @androidx.annotation.Px size: Int): Boolean =
        drawable.getLayerWidth(index) == size && drawable.getLayerHeight(index) == size &&
            drawable.getLayerGravity(index) == Gravity.CENTER &&
            drawable.getLayerInsetLeft(index) == 0 && drawable.getLayerInsetRight(index) == 0 &&
            drawable.getLayerInsetTop(index) == 0 && drawable.getLayerInsetBottom(index) == 0 &&
            drawable.getLayerInsetStart(index) == 0 && drawable.getLayerInsetEnd(index) == 0
}
