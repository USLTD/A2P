package io.github.usltd.a2p

import io.github.usltd.a2p.core.config.*
import org.junit.Assert.*
import org.junit.Test

class ScopePolicyTest {
    private val disabled = Feature.entries.associateWith { false } + (Feature.ENABLED to true)

    @Test fun coreScopeAlwaysDesiredEvenWithMasterDisabled() {
        val config = Config(mapOf(Feature.ENABLED to false))
        assertEquals(setOf(ScopePolicy.CORE_PACKAGE), ScopePolicy.desiredPackages(config))
        assertEquals(setOf(ScopePolicy.CORE_PACKAGE), ScopePolicy.missingCore(emptyList()))
        assertTrue(ScopePolicy.missingCore(listOf(ScopePolicy.CORE_PACKAGE)).isEmpty())
        assertTrue(config.requiredTargets.isEmpty())
    }

    @Test fun recommendationsDoNotGrantOrRequireHosts() {
        assertEquals(setOf(ScopePolicy.CORE_PACKAGE, TARGET, SYSTEM_UI_TARGET), ScopePolicy.recommendedPackages)
        assertEquals(setOf(ScopePolicy.CORE_PACKAGE, TARGET), ScopePolicy.desiredPackages(Config(emptyMap())))
        assertEquals(setOf(SYSTEM_UI_TARGET), ScopePolicy.missingHosts(setOf(HookTarget.SYSTEM_UI), listOf(TARGET)))
        assertTrue(ScopePolicy.missingHosts(emptySet(), emptyList()).isEmpty())
        assertTrue(ScopePolicy.missingHosts(setOf(HookTarget.SETTINGS), listOf(TARGET)).isEmpty())
        assertEquals(setOf(TARGET), ScopePolicy.missingHosts(setOf(HookTarget.SETTINGS), emptyList()))
    }

    @Test fun defaultsRequireOnlySettings() {
        assertEquals(setOf(HookTarget.SETTINGS), Config(emptyMap()).requiredTargets)
        assertFalse(Config(emptyMap())[Feature.VOLUME])
    }
    @Test fun disabledMasterRequiresNothing() {
        assertTrue(Config(mapOf(Feature.ENABLED to false, Feature.VOLUME to true)).requiredTargets.isEmpty())
    }
    @Test fun volumeDoesNotRequireSettings() {
        val config = Config(disabled + (Feature.VOLUME to true))
        assertEquals(setOf(HookTarget.SYSTEM_UI), config.requiredTargets)
    }
    @Test fun homepageDependenciesDoNotRequestScopeAlone() {
        assertTrue(Config(disabled + (Feature.PERSONALIZE to true) + (Feature.ABOUT to true)).requiredTargets.isEmpty())
    }
    @Test fun changesOnlyAffectRelevantTargets() {
        val before = Config(emptyMap())
        val after = Config(mapOf(Feature.VOLUME to true))
        assertEquals(setOf(HookTarget.SYSTEM_UI), before.changedTargets(after))
        assertEquals(setOf(HookTarget.SYSTEM_UI), after.changedTargets(before))
        assertEquals(setOf(HookTarget.SETTINGS), before.changedTargets(Config(mapOf(Feature.DISPLAY to false))))
    }
    @Test fun unrelatedScopesAreIgnored() {
        assertEquals(setOf(HookTarget.SYSTEM_UI), HookTarget.fromPackages(listOf("android", "com.android.systemui", "other.app")))
    }
}
