package io.github.usltd.a2p.hooks.settings.homepage

import android.content.Context
import android.graphics.drawable.Drawable
import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import android.widget.ImageView
import androidx.core.graphics.toColorInt
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.param.PackageParam
import io.github.usltd.a2p.core.config.Config
import io.github.usltd.a2p.core.config.HomeLayout
import io.github.usltd.a2p.core.config.TARGET
import io.github.usltd.a2p.hooks.core.SettingsHookContext
import io.github.usltd.a2p.hooks.core.safe
import kotlin.math.roundToInt

internal class HomepageHooks(host: PackageParam, cl: ClassLoader, cfg: Config) : SettingsHookContext(host, cl, cfg) {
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
    fun account() = safe("account setup") {
        onCreate(top, "account order") { f ->
            val account = find(f, "top_level_account_category")
            val network = find(f, "top_level_connectivity_category")
            if (account != null && network != null && group.isInstance(account) && group.isInstance(network) && order(account) == -90 && order(network) == -130) setOrder(account, -140)
        }
    }
    fun personalize() = safe("Personalize setup") {
        val fragment = "com.android.settings.personalize.PersonalizeFragment"
        cls(fragment)
        val hp = cls("com.android.settings.widget.HomepagePreference")
        val key = "personalize"
        onCreate(top, "Personalize") action@ { f ->
            val cat = find(f, "top_level_personalize_category") ?: return@action
            val display = find(f, "top_level_display") ?: return@action
            if (!group.isInstance(cat) || !pref.isInstance(display) || find(f, key) != null || find(f, "personalize") != null) return@action
            val c = ctx(cat)
            fun id(n: String, t: String) = c.resources.getIdentifier(n, t, TARGET)
            val titleId = id("axion_hub_title", "string"); if (titleId == 0) return@action
            val p = hp.getConstructor(Context::class.java).newInstance(c)
            setKey(p, key); title(p, c.getText(titleId)); summary(p, "Customize your device")
            setOrder(p, order(display) + 1); setFragment(p, fragment)
            val base = id("ic_homepage_wallpaper", "drawable")
            val glyph = id("ic_dashboard", "drawable")
            val tint = id("homepage_wallpaper_foreground", "color")
            if (base != 0) {
                val d = c.getDrawable(base)?.mutate()
                if (d is LayerDrawable && glyph != 0 && tint != 0 && d.numberOfLayers >= 2) {
                    c.getDrawable(glyph)?.mutate()?.let { it.setTint(c.getColor(tint)); d.setDrawable(1, it) }
                }
                if (d != null) pref.getMethod("setIcon", Drawable::class.java).invoke(p, d)
            }
            if (add(cat, p) && cfg.layout != HomeLayout()) applyHomepage(f)
        }
    }
    fun customHomepage() = safe("custom homepage setup") {
        onCreate(top, "custom homepage") { f -> applyHomepage(f) }
    }
    private fun applyHomepage(f: Any) {
        val s = screen(f)
        // Reuse only the order slots of known, existing sibling preferences.
        // Unknown/dynamically added preferences retain their original order.
        fun reorder(parentGroup: Any, requested: List<String>) {
            val children = requested.mapNotNull { row(s, it)?.takeIf { p -> parent(p) === parentGroup } }
            val slots = children.map { order(it) }.sorted()
            if (slots.distinct().size != slots.size) return // no ambiguous tie breaking
            children.zip(slots).forEach { (p,n) -> setOrder(p,n) }
        }
        if (cfg.layout.groups.isNotEmpty()) safe("group order") { reorder(s, cfg.layout.groups) }
        cfg.layout.rows.forEach { (groupKey, keys) -> safe("row order $groupKey") {
            val g = row(s, groupKey) ?: return@safe
            if (group.isInstance(g)) reorder(g, keys)
        } }
        cfg.layout.styles.forEach { (key, style) -> safe("row icon $key") {
            val p = row(s, key) ?: return@safe
            val c = ctx(p)
            val base = pref.getMethod("getIcon").invoke(p) as? LayerDrawable ?: return@safe
            if (base.numberOfLayers != 2 || !cls("com.android.settingslib.widget.AdaptiveIconShapeDrawable").isInstance(base.getDrawable(0))) return@safe
            val d = base.mutate() as LayerDrawable
            if (style.glyph.isNotEmpty()) {
                val id = c.resources.getIdentifier(style.glyph, "drawable", TARGET)
                val replacement = if (id == 0) null else c.getDrawable(id) as? LayerDrawable
                if (replacement != null && replacement.numberOfLayers == 2) d.setDrawable(1, replacement.getDrawable(1).mutate())
            }
            if (style.background.isNotEmpty()) d.getDrawable(0).setTint(style.background.toColorInt())
            if (style.foreground.isNotEmpty()) d.getDrawable(1).setTint(style.foreground.toColorInt())
            pref.getMethod("setIcon", Drawable::class.java).invoke(p,d)
        } }
    }
    fun icons() = safe("icon setup") {
        val helper = cls("com.android.settings.widget.HomepagePreferenceLayoutHelper")
        val holder = cls("androidx.preference.PreferenceViewHolder")
        val shape = cls("com.android.settingslib.widget.AdaptiveIconShapeDrawable")
        after(helper.getDeclaredMethod("onBindViewHolder", holder), "icon centering") action@ { _, args ->
            val image = holder.getMethod("findViewById", int).invoke(args[0], android.R.id.icon) as? ImageView ?: return@action
            val original = image.drawable as? LayerDrawable ?: return@action
            if (original.numberOfLayers != 2 || !shape.isInstance(original.getDrawable(0))) return@action
            val d = original.mutate() as LayerDrawable
            val density = image.resources.displayMetrics.density
            for (i in 0..1) {
                val size = ((if (i == 0) 40 else 24) * density).roundToInt()
                d.setLayerInset(i, 0, 0, 0, 0); d.setLayerInsetRelative(i, 0, 0, 0, 0)
                d.setLayerSize(i, size, size); d.setLayerGravity(i, Gravity.CENTER)
            }
            image.setImageDrawable(null); image.setImageDrawable(d); image.requestLayout()
        }
    }

}
