package io.github.usltd.a2p

import io.github.usltd.a2p.core.config.*
import org.junit.Assert.*
import org.junit.Test

class ScopePolicyTest {
    private val disabled = Feature.entries.associateWith { false } + (Feature.ENABLED to true)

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
