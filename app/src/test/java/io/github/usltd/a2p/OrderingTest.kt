package io.github.usltd.a2p

import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.data.root.AffectedApps
import org.junit.Assert.assertEquals
import org.junit.Test

class OrderingTest {
    @Test fun settingsUsesFixedRootCommand() {
        assertEquals("am force-stop --user current com.android.settings", AffectedApps.command(HookTarget.SETTINGS))
    }
}
