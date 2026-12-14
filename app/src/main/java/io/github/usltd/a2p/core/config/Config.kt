package io.github.usltd.a2p.core.config

import com.highcapable.yukihookapi.hook.xposed.preference.YukiHookPreferences

internal data class Config(val flags: Map<Feature, Boolean>, val layout: HomeLayout = HomeLayout()) {
    operator fun get(feature: Feature) = flags[feature] ?: feature.default

    fun activeFeatures(target: HookTarget): Set<Feature> =
        if (!this[Feature.ENABLED]) emptySet()
        else Feature.entries.filterTo(linkedSetOf()) { feature ->
            feature.target == target && when (feature) {
                Feature.ICONS -> this[Feature.HOME]
                Feature.ACCOUNT, Feature.PERSONALIZE, Feature.ABOUT -> this[feature] && this[Feature.HOME]
                Feature.AVATAR, Feature.DETAILS -> this[Feature.ABOUT] && this[Feature.HOME]
                else -> this[feature]
            }
        }

    val requiredTargets: Set<HookTarget>
        get() = HookTarget.entries.filterTo(linkedSetOf()) { activeFeatures(it).isNotEmpty() }

    fun changedTargets(next: Config): Set<HookTarget> =
        HookTarget.entries.filterTo(linkedSetOf()) { target ->
            activeFeatures(target) != next.activeFeatures(target) ||
                (target == HookTarget.SETTINGS && layout != next.layout &&
                    (Feature.HOME in activeFeatures(target) || Feature.HOME in next.activeFeatures(target)))
        }

    companion object {
        fun read(preferences: YukiHookPreferences) = Config(
            Feature.entries.associateWith { it.read(preferences) },
            HomeLayout.decode(preferences.getString(HomeLayout.KEY, ""))
        )
    }
}
