package io.github.usltd.a2p

import io.github.usltd.a2p.core.config.*
import org.junit.Assert.*
import org.junit.Test

class RestartPlanTest {
    private val settings = HookTarget.SETTINGS
    private val systemUi = HookTarget.SYSTEM_UI
    private val grants = setOf(settings, systemUi)
    private val defaults = Config(emptyMap())
    private val volume = Config(mapOf(Feature.VOLUME to true))
    private fun observe(previous: RestartPlan?, config: Config = defaults,
        scopes: Set<HookTarget> = grants, code: Int = 80, boot: Int? = 10,
        legacy: Set<HookTarget> = emptySet()) =
        RestartPlan.observe(previous, config, scopes, code, boot, legacy)
    private fun baseline() = observe(null).restarted(settings)

    @Test fun initialUnknownStateAndLegacyAreConservative() {
        assertEquals(setOf(settings), observe(null).pendingTargets)
        assertEquals(grants, observe(null, legacy = setOf(systemUi)).pendingTargets)
        assertTrue(baseline().pendingTargets.isEmpty())
    }

    @Test fun revertingBeforeRestartClearsOnlyChangedTarget() {
        val plan = observe(baseline(), volume)
        assertEquals(setOf(systemUi), plan.pendingTargets)
        assertTrue(observe(plan).pendingTargets.isEmpty())
        val both = observe(plan, Config(mapOf(Feature.VOLUME to true, Feature.HOME to false)))
        assertEquals(grants, both.pendingTargets)
        assertEquals(setOf(settings), both.restarted(systemUi).pendingTargets)
    }

    @Test fun scopeAndDependencyRules() {
        val noScope = observe(null, volume, emptySet())
        assertTrue(noScope.pendingTargets.isEmpty())
        val granted = observe(noScope, volume, setOf(systemUi))
        assertEquals(setOf(systemUi), granted.pendingTargets)
        assertTrue(observe(granted, volume, emptySet()).pendingTargets.isEmpty())
        assertEquals(setOf(systemUi), observe(granted.restarted(systemUi), volume, emptySet()).pendingTargets)
        val homeOff = Config(mapOf(Feature.HOME to false))
        val known = observe(null, homeOff).restarted(settings)
        assertTrue(observe(known, Config(mapOf(Feature.HOME to false, Feature.PERSONALIZE to false))).pendingTargets.isEmpty())
    }

    @Test fun bootBoundaryAndVersionUpgrade() {
        val pending = observe(baseline(), volume)
        assertTrue(pending.afterBoot(11).pendingTargets.isEmpty())
        assertEquals(setOf(systemUi), pending.afterBoot(null).pendingTargets)
        val changedAfterBoot = observe(pending, defaults, boot = 11)
        assertEquals(setOf(systemUi), changedAfterBoot.pendingTargets)
        assertEquals(setOf(settings), observe(baseline(), code = 81).pendingTargets)
        assertEquals(grants, observe(pending, volume, code = 81).pendingTargets)
    }

    @Test fun nativeChipsAreIndependentAndOptIn() {
        val flags = Feature.entries.associateWith { false } + (Feature.ENABLED to true)
        val config = Config(flags + (Feature.NATIVE_CHIPS to true))
        assertFalse(defaults[Feature.NATIVE_CHIPS])
        assertEquals(setOf(Feature.NATIVE_CHIPS), config.activeFeatures(systemUi))
        assertEquals(setOf(systemUi), config.requiredTargets)
        assertEquals(setOf(systemUi), Config(flags).changedTargets(config))
    }

    @Test fun persistedPlanRoundTrips() {
        val plan = observe(baseline(), volume)
        val json = kotlinx.serialization.json.Json
        assertEquals(plan, json.decodeFromString(RestartPlan.serializer(), json.encodeToString(RestartPlan.serializer(), plan)))
    }
}
