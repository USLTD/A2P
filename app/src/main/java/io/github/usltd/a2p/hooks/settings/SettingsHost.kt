package io.github.usltd.a2p.hooks.settings

import android.content.Context
import android.graphics.drawable.Drawable
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.hooks.core.reflection.HostClasses
import io.github.usltd.a2p.hooks.core.resources.HostResources
import java.lang.reflect.Method
import java.util.concurrent.ConcurrentHashMap

/** Shared by all Settings features in one process. Optional members resolve independently. */
internal class SettingsHost(loader: ClassLoader) {
    val classes = HostClasses(loader)
    val resources = HostResources(HookTarget.SETTINGS)

    val int = Int::class.javaPrimitiveType!!
    val bool = Boolean::class.javaPrimitiveType!!
    val text = CharSequence::class.java
    val top by lazy { classes.resolve("com.android.settings.homepage.TopLevelSettings") }
    val pref by lazy { classes.resolve("androidx.preference.Preference") }
    val group by lazy { classes.resolve("androidx.preference.PreferenceGroup") }
    val adaptiveShape by lazy { classes.resolve("com.android.settingslib.widget.AdaptiveIconShapeDrawable") }

    private val findByFragment = ConcurrentHashMap<Class<*>, Method>()
    private val screenByFragment = ConcurrentHashMap<Class<*>, Method>()
    fun find(fragment: Any, key: String): Any? =
        findByFragment.computeIfAbsent(fragment.javaClass) { it.getMethod("findPreference", text) }
            .invoke(fragment, key)
    fun screen(fragment: Any): Any =
        screenByFragment.computeIfAbsent(fragment.javaClass) { it.getMethod("getPreferenceScreen") }
            .invoke(fragment)!!

    val findRow by lazy { group.getMethod("findPreference", text) }
    val getOrder by lazy { pref.getMethod("getOrder") }
    val setOrder by lazy { pref.getMethod("setOrder", int) }
    val getParent by lazy { pref.getMethod("getParent") }
    val addPreference by lazy { group.getMethod("addPreference", pref) }
    val removePreference by lazy { group.getMethod("removePreference", pref) }
    val getFragment by lazy { pref.getMethod("getFragment") }
    val setFragment by lazy { pref.getMethod("setFragment", String::class.java) }
    val getContext by lazy { pref.getMethod("getContext") }
    val setKey by lazy { pref.getMethod("setKey", String::class.java) }
    val setTitle by lazy { pref.getMethod("setTitle", text) }
    val setSummary by lazy { pref.getMethod("setSummary", text) }
    val getIcon by lazy { pref.getMethod("getIcon") }
    val setIcon by lazy { pref.getMethod("setIcon", Drawable::class.java) }
    val setVisible by lazy { pref.getMethod("setVisible", bool) }
    val getPreferenceCount by lazy { group.getMethod("getPreferenceCount") }
    val getPreference by lazy { group.getMethod("getPreference", int) }
    val preferenceConstructor by lazy { pref.getConstructor(Context::class.java) }
}
