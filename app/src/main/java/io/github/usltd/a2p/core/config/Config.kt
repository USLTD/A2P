package io.github.usltd.a2p.core.config

import com.highcapable.yukihookapi.hook.xposed.preference.YukiHookPreferences

internal data class Config(val flags: Map<Feature, Boolean>, val layout: HomeLayout = HomeLayout()) {
    operator fun get(feature: Feature) = flags[feature] ?: feature.default

    companion object {
        fun read(preferences: YukiHookPreferences) = Config(
            Feature.entries.associateWith { it.read(preferences) },
            HomeLayout.decode(preferences.getString(HomeLayout.KEY, ""))
        )
    }
}
