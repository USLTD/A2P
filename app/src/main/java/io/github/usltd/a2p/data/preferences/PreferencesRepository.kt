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
    fun open(): YukiHookPreferences = context.preferences(PREFS).also {
        check(it.isAvailable && it.isWritable) { "Shared preferences unavailable or read-only" }
    }

    fun saveFlags(p: YukiHookPreferences, updates: Map<Feature, Boolean>): Config {
        check(p.isAvailable && p.isWritable)
        val editor = p.edit()
        updates.forEach { (feature, value) -> editor.putBoolean(feature.key, value) }
        check(editor.commit()) { "Xposed service did not confirm the write" }
        return Config.read(p).also { stored -> check(updates.all { (feature, value) -> stored[feature] == value }) }
    }

    fun replace(p: YukiHookPreferences, config: Config): Config =
        saveFlags(p, Feature.entries.associateWith { config[it] })

    // Retired homepage preferences are left untouched for downgrade recovery.
    // They cannot affect this version's configuration or hooks.
}
