package io.github.usltd.a2p.core.config

import com.highcapable.yukihookapi.hook.xposed.preference.YukiHookPreferences

internal data class Config(val flags: Map<Feature, Boolean>) {
    operator fun get(feature: Feature) = flags[feature] ?: feature.default

    fun activeFeatures(target: HookTarget): Set<Feature> =
        if (!this[Feature.ENABLED]) emptySet()
        else Feature.entries.filterTo(linkedSetOf()) { feature ->
            feature.target == target && this[feature] &&
                (feature !in homepageDependencies || this[Feature.HOME])
        }

    val requiredTargets: Set<HookTarget>
        get() = HookTarget.entries.filterTo(linkedSetOf()) { activeFeatures(it).isNotEmpty() }

    fun changedTargets(next: Config): Set<HookTarget> =
        HookTarget.entries.filterTo(linkedSetOf()) { activeFeatures(it) != next.activeFeatures(it) }

    companion object {
        private val homepageDependencies = setOf(Feature.PERSONALIZE, Feature.ABOUT)
        // Old layout/color/icon keys are deliberately not read by the new runtime.
        fun read(preferences: YukiHookPreferences) = Config(
            Feature.entries.associateWith { it.read(preferences) }
        )
    }
}
