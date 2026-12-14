package io.github.usltd.a2p.hooks.settings.homepage

import android.content.Context
import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import android.widget.ImageView
import io.github.usltd.a2p.core.config.RowStyle
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.param.PackageParam
import io.github.usltd.a2p.core.config.Config
import io.github.usltd.a2p.core.config.HomeCatalog
import io.github.usltd.a2p.core.config.HomepageLayoutPolicy
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.core.config.HomeLayout
import io.github.usltd.a2p.core.config.HomepageGlyph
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
    /** Insert restored rows first, then apply custom order and appearance exactly once. */
    fun customize() = safe("homepage customization setup") {
        onCreate(top, "homepage customization") { f ->
            if (cfg[Feature.PERSONALIZE]) safe("Personalize") { personalize(f) }
            if (cfg[Feature.ACCOUNT] && cfg.layout.groups.isEmpty()) safe("account order") {
                val account = find(f, HomepageLayoutPolicy.ACCOUNT_GROUP)
                val network = find(f, "top_level_connectivity_category")
                if (account != null && network != null && group.isInstance(account) &&
                    group.isInstance(network) && order(account) == -90 && order(network) == -130) setOrder(account, -140)
            }
            if (cfg.layout != HomeLayout()) applyHomepage(f)
        }
    }

    private fun personalize(f: Any) {
        val fragment = "com.android.settings.personalize.PersonalizeFragment"
        cls(fragment)
        val hp = cls("com.android.settings.widget.HomepagePreference")
        val key = HomepageLayoutPolicy.PERSONALIZE
        val existing = find(f, HomepageLayoutPolicy.LEGACY_PERSONALIZE)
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
        val base = members.resources.drawable(resources, HomepageGlyph.WALLPAPER.resourceName)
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

    private fun applyHomepage(f: Any) {
        val s = screen(f)
        fun reorder(parentGroup: Any, requested: List<String>) {
            val children = requested.mapNotNull { row(s, it)?.takeIf { p -> parent(p) === parentGroup } }
            if (children.size < 2) return
            val count = members.getPreferenceCount.invoke(parentGroup) as Int
            val reserved = (0 until count).mapNotNull { index ->
                val sibling = members.getPreference.invoke(parentGroup, index)
                if (sibling == null || children.any { it === sibling }) null else order(sibling)
            }.toSet()
            val old = children.map { order(it) }
            val slots = HomepageLayoutPolicy.orderSlots(old, reserved) ?: return
            try {
                children.zip(slots).forEach { (p,n) -> if (order(p) != n) setOrder(p,n) }
            } catch (e: Exception) {
                children.zip(old).forEach { (p,n) -> safe("restore order") { setOrder(p,n) } }
                throw e
            }
        }
        if (cfg.layout.groups.isNotEmpty()) safe("group order") {
            reorder(s, HomepageLayoutPolicy.groups(cfg.layout, cfg[Feature.ACCOUNT]))
        }
        cfg.layout.rows.keys.forEach { groupKey -> safe("row order $groupKey") {
            val catalog = HomeCatalog.groupsByKey[groupKey] ?: return@safe
            val g = row(s, groupKey) ?: return@safe
            if (group.isInstance(g)) reorder(g, HomepageLayoutPolicy.rows(cfg.layout, catalog, cfg[Feature.PERSONALIZE]))
        } }
        cfg.layout.styles.forEach { (key, style) -> safe("row icon $key") {
            val p = row(s, key) ?: return@safe
            val c = ctx(p)
            val base = members.getIcon.invoke(p) as? LayerDrawable ?: return@safe
            if (base.numberOfLayers != 2 || !members.adaptiveShape.isInstance(base.getDrawable(0))) return@safe
            val d = base.mutate() as LayerDrawable
            val glyph = style.selectedGlyph ?: return@safe
            if (glyph != HomepageGlyph.ORIGINAL) {
                val id = members.resources.drawable(c.resources, glyph.resourceName)
                val replacement = if (id == 0) null else c.getDrawable(id) as? LayerDrawable
                if (replacement != null && replacement.numberOfLayers == 2) d.setDrawable(1, replacement.getDrawable(1).mutate())
            }
            RowStyle.parseColor(style.background)?.let { d.getDrawable(0).setTint(it) }
            RowStyle.parseColor(style.foreground)?.let { d.getDrawable(1).setTint(it) }
            members.setIcon.invoke(p, d)
        } }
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
