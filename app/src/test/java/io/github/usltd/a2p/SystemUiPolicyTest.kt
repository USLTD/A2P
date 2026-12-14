package io.github.usltd.a2p

import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.data.root.AffectedApps
import org.junit.Assert.*
import org.junit.Test

class SystemUiPolicyTest {
    @Test fun qsShadeIsOptInAndIndependentOfVolume() {
        val flags = Feature.entries.associateWith { false } + (Feature.ENABLED to true)
        val config = Config(flags + (Feature.QS_SHADE to true))
        assertFalse(Feature.QS_SHADE.default)
        assertFalse(config[Feature.VOLUME])
        assertEquals(setOf(HookTarget.SYSTEM_UI), config.requiredTargets)
        assertEquals(setOf(Feature.QS_SHADE), config.activeFeatures(HookTarget.SYSTEM_UI))
        assertEquals(setOf(HookTarget.SYSTEM_UI), Config(flags).changedTargets(config))
    }

    @Test fun systemUiNeverUsesForceStop() {
        val command = AffectedApps.command(HookTarget.SYSTEM_UI)
        assertTrue(command.contains("pidof com.android.systemui"))
        assertTrue(command.contains("kill -TERM"))
        assertFalse(command.contains("force-stop"))
        assertFalse(command.contains("com.android.settings"))
        assertEquals("adb reboot", AffectedApps.rebootCommand)
        assertTrue(AffectedApps.systemUiAdbCommand.contains("su -c"))
        assertTrue(AffectedApps.command(HookTarget.SETTINGS).contains("force-stop"))
    }
}
