package io.github.usltd.a2p.data.preferences

import io.github.usltd.a2p.core.config.*
import android.content.Context
import com.highcapable.yukihookapi.hook.factory.preferences
import com.highcapable.yukihookapi.hook.xposed.preference.YukiHookPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Only instantiated in the module application process by Hilt. */
@Singleton
internal class PreferencesRepository @Inject constructor(@ApplicationContext private val context: Context) {
    fun open(): YukiHookPreferences = context.preferences(PREFS).also { check(it.isAvailable && it.isWritable) { "Shared preferences unavailable or read-only" } }
    fun saveFlags(p: YukiHookPreferences, updates: Map<Feature, Boolean>, resetLayout: Boolean = false): Config {
        check(p.isAvailable && p.isWritable)
        val editor = p.edit()
        updates.forEach { (feature, value) -> editor.putBoolean(feature.key, value) }
        if (resetLayout) editor.putString(HomeLayout.KEY, "")
        check(editor.commit()) { "Xposed service did not confirm the write" }
        return Config.read(p).also { stored -> check(updates.all { (feature, value) -> stored[feature] == value }); if (resetLayout) check(stored.layout == HomeLayout()) }
    }
    fun saveLayout(p: YukiHookPreferences, layout: HomeLayout): HomeLayout {
        check(p.isAvailable && p.isWritable)
        val value = layout.encode()
        check(p.edit().putString(HomeLayout.KEY, value).commit()) { "Xposed service did not confirm the write" }
        return Config.read(p).layout.also { check(it == layout) { "Layout readback did not match" } }
    }
    fun replace(p: YukiHookPreferences, config: Config): Config {
        check(p.isAvailable && p.isWritable)
        val editor = p.edit()
        Feature.entries.forEach { editor.putBoolean(it.key, config[it]) }
        editor.putString(HomeLayout.KEY, config.layout.encode())
        check(editor.commit()) { "Xposed service did not confirm the write" }
        return Config.read(p).also { check(it == config) { "Configuration readback did not match" } }
    }
}
