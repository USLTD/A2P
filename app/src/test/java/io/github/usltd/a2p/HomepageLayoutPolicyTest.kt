package io.github.usltd.a2p

import io.github.usltd.a2p.core.config.*
import org.junit.Assert.*
import org.junit.Test

class HomepageLayoutPolicyTest {
    private val group = HomeCatalog.groupsByKey.getValue("top_level_personalize_category")

    @Test fun legacyPersonalizeKeyIsCanonical() {
        assertEquals("personalize", HomepageLayoutPolicy.canonicalRowKey("a2p_personalize"))
        assertEquals("personalize", HomepageLayoutPolicy.canonicalRowKey("personalize"))
        assertEquals("unknown", HomepageLayoutPolicy.canonicalRowKey("unknown"))
    }

    @Test fun hiddenPersonalizeRetainsItsSlot() {
        val original = HomepageLayoutPolicy.allRows(HomeLayout(), group)
        val visible = HomepageLayoutPolicy.rows(HomeLayout(), group, false)
        val changed = HomepageLayoutPolicy.moveRows(HomeLayout(), group, visible.reversed(), false)
        assertEquals(visible.reversed(), HomepageLayoutPolicy.rows(changed, group, false))
        val restored = HomepageLayoutPolicy.rows(changed, group, true)
        assertEquals(original.indexOf("personalize"), restored.indexOf("personalize"))
        assertEquals(original.toSet(), restored.toSet())
    }

    @Test fun resetToDefaultOrderRemovesOverride() {
        val defaults = HomeCatalog.defaultGroups(true)
        val custom = HomepageLayoutPolicy.moveGroups(HomeLayout(), defaults.reversed(), true)
        assertEquals(defaults.reversed(), HomepageLayoutPolicy.groups(custom, true))
        assertTrue(HomepageLayoutPolicy.moveGroups(custom, defaults, true).groups.isEmpty())
        val rows = HomepageLayoutPolicy.rows(HomeLayout(), group, true)
        val customRows = HomepageLayoutPolicy.moveRows(HomeLayout(), group, rows.reversed(), true)
        assertTrue(HomepageLayoutPolicy.moveRows(customRows, group, rows, true).rows.isEmpty())
    }

    @Test fun slotsHandleTiesAndUnknownSiblings() {
        assertEquals(listOf(-20, -19, -10), HomepageLayoutPolicy.orderSlots(listOf(-10, -20, -19), emptySet()))
        assertEquals(listOf(-20, -18, -10), HomepageLayoutPolicy.orderSlots(listOf(-20, -20, -10), setOf(-19)))
        assertNull(HomepageLayoutPolicy.orderSlots(listOf(Int.MAX_VALUE, Int.MAX_VALUE), emptySet()))
    }

    @Test fun internalFixesFollowParentFeatures() {
        val flags = Feature.entries.associateWith { false } + mapOf(Feature.ENABLED to true, Feature.HOME to true)
        val home = Config(flags)
        assertEquals(setOf(Feature.HOME, Feature.ICONS), home.activeFeatures(HookTarget.SETTINGS))
        val about = Config(flags + (Feature.ABOUT to true))
        assertTrue(about.activeFeatures(HookTarget.SETTINGS).containsAll(setOf(Feature.AVATAR, Feature.DETAILS)))
        assertFalse(Config(flags + (Feature.HOME to false)).activeFeatures(HookTarget.SETTINGS).contains(Feature.ICONS))
        assertEquals(emptySet<HookTarget>(), home.changedTargets(Config(flags + (Feature.ICONS to true))))
    }
}
