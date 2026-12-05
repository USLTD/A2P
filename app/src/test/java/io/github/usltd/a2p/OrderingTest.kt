package io.github.usltd.a2p

import io.github.usltd.a2p.core.config.HomeCatalog
import io.github.usltd.a2p.core.config.RowStyle
import io.github.usltd.a2p.core.config.completeOrder
import io.github.usltd.a2p.data.root.AffectedApps
import io.github.usltd.a2p.ui.screens.homepage.moved
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrderingTest {
    @Test fun affectedScopeIsSettingsOnly() {
        assertEquals(listOf("com.android.settings"), AffectedApps.packages)
        assertEquals("adb shell am force-stop --user current com.android.settings", AffectedApps.adbCommand)
    }
    @Test fun movesAreBoundedAndPreserveMembership() {
        val group = HomeCatalog.groups.first { it.rows.size > 2 }
        val keys = group.rows.map { it.key }
        assertEquals(keys.last(), moved(keys, keys.lastIndex, 0).first())
        assertEquals(keys.toSet(), moved(keys, 0, keys.lastIndex).toSet())
        assertEquals(keys, moved(keys, -1, 0))
        assertEquals(keys, moved(keys, 0, keys.size))
        assertEquals(keys, moved(keys, 1, 1))
    }
    @Test fun staleKeysCannotEnterEditorOrder() {
        assertEquals(listOf("b", "a", "c"), completeOrder(listOf("unknown", "b", "b"), listOf("a", "b", "c")))
    }
    @Test fun hexAndGlyphValidation() {
        assertTrue(RowStyle("ic_homepage_network", "#A8C7FA", "").valid())
        assertFalse(RowStyle("unknown", "#A8C7FA", "").valid())
        assertFalse(RowStyle(background = "#1234").valid())
    }
}
