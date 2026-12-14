package io.github.usltd.a2p.hooks.core

import android.content.Context
import android.os.Bundle
import com.highcapable.yukihookapi.hook.param.PackageParam
import java.lang.reflect.Executable
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.hooks.settings.SettingsHost

internal abstract class SettingsHookContext(
    protected val host: PackageParam,
    protected val members: SettingsHost,
    protected val cfg: Config,
) {
    protected fun cls(name: String) = members.classes.resolve(name)
    protected val top get() = members.top
    protected val pref get() = members.pref
    protected val group get() = members.group
    protected val int get() = members.int
    protected val bool get() = members.bool
    protected val dash = "com.android.settings.deviceinfo.axion.AxionAboutFragment"
    protected val details = "com.android.settings.deviceinfo.aboutphone.MyDeviceInfoFragment"
    protected val dashKey = "a2p_axion_dashboard"
    protected fun after(m: Executable, name: String, block: (Any, List<Any?>) -> Unit) = with(host) {
        m.intercept {
            val original = proceed() // Never swallow or repeat host exceptions.
            safe(name) { instanceOrNull?.let { block(it, args) } }
            original
        }
    }
    protected fun onCreate(c: Class<*>, name: String, block: (Any) -> Unit) = after(c.getDeclaredMethod("onCreate", Bundle::class.java), name) { o, _ -> block(o) }
    protected fun find(fragment: Any, key: String): Any? = members.find(fragment, key)
    protected fun screen(f: Any): Any = members.screen(f)
    protected fun row(s: Any, key: String): Any? = members.findRow.invoke(s, key)
    protected fun order(p: Any): Int = members.getOrder.invoke(p) as Int
    protected fun setOrder(p: Any, n: Int) { members.setOrder.invoke(p, n) }
    protected fun parent(p: Any) = members.getParent.invoke(p)
    protected fun add(g: Any, p: Any) = members.addPreference.invoke(g, p) == true
    protected fun remove(g: Any, p: Any) = members.removePreference.invoke(g, p) == true
    protected fun setFragment(p: Any, name: String) { members.setFragment.invoke(p, name) }
    protected fun ctx(p: Any) = members.getContext.invoke(p) as Context
    protected fun setKey(p: Any, key: String) { members.setKey.invoke(p, key) }
    protected fun title(p: Any, s: CharSequence) { members.setTitle.invoke(p, s) }
    protected fun summary(p: Any, s: CharSequence) { members.setSummary.invoke(p, s) }
    protected fun move(s: Any, key: String, from: Any, to: Any, newOrder: Int) {
        val p = row(s, key) ?: return
        if (!pref.isInstance(p) || parent(p) !== from || from === to) return
        val old = order(p); if (!remove(from, p)) return
        try { setOrder(p, newOrder); check(add(to, p)) }
        catch (t: Throwable) {
            safe("rollback $key") { if (parent(p) === to) remove(to, p); setOrder(p, old); if (parent(p) == null) add(from, p) }
            throw t
        }
    }
}
