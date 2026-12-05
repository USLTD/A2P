package io.github.usltd.a2p.hooks.core

import android.content.Context
import android.os.Bundle
import com.highcapable.yukihookapi.hook.param.PackageParam
import java.lang.reflect.Executable
import io.github.usltd.a2p.core.config.*

internal abstract class SettingsHookContext(protected val host: PackageParam, protected val cl: ClassLoader, protected val cfg: Config) {
    protected fun cls(name: String) = Class.forName(name, false, cl)
    protected val top get() = cls("com.android.settings.homepage.TopLevelSettings")
    protected val pref get() = cls("androidx.preference.Preference")
    protected val group get() = cls("androidx.preference.PreferenceGroup")
    protected val int = Int::class.javaPrimitiveType!!
    protected val bool = Boolean::class.javaPrimitiveType!!
    protected val text = CharSequence::class.java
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
    protected fun find(fragment: Any, key: String): Any? = fragment.javaClass.getMethod("findPreference", text).invoke(fragment, key)
    protected fun screen(f: Any): Any = f.javaClass.getMethod("getPreferenceScreen").invoke(f)!!
    protected fun row(s: Any, key: String): Any? = group.getMethod("findPreference", text).invoke(s, key)
    protected fun order(p: Any): Int = pref.getMethod("getOrder").invoke(p) as Int
    protected fun setOrder(p: Any, n: Int) { pref.getMethod("setOrder", int).invoke(p, n) }
    protected fun parent(p: Any) = pref.getMethod("getParent").invoke(p)
    protected fun add(g: Any, p: Any) = group.getMethod("addPreference", pref).invoke(g, p) == true
    protected fun remove(g: Any, p: Any) = group.getMethod("removePreference", pref).invoke(g, p) == true
    protected fun setFragment(p: Any, name: String) { pref.getMethod("setFragment", String::class.java).invoke(p, name) }
    protected fun ctx(p: Any) = pref.getMethod("getContext").invoke(p) as Context
    protected fun setKey(p: Any, key: String) { pref.getMethod("setKey", String::class.java).invoke(p, key) }
    protected fun title(p: Any, s: CharSequence) { pref.getMethod("setTitle", text).invoke(p, s) }
    protected fun summary(p: Any, s: CharSequence) { pref.getMethod("setSummary", text).invoke(p, s) }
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
