package io.github.usltd.a2p

import io.github.usltd.a2p.core.config.HomeCatalog
import io.github.usltd.a2p.core.config.HomepageGlyph
import io.github.usltd.a2p.core.config.RowStyle
import io.github.usltd.a2p.hooks.core.reflection.HostClasses
import org.junit.Assert.*
import org.junit.Test

class ResourcePolicyTest {
    @Test fun glyphWireNamesRemainStable() {
        assertEquals(15, HomepageGlyph.entries.size)
        assertEquals(HomepageGlyph.ORIGINAL, HomepageGlyph.fromResourceName(""))
        assertEquals(HomepageGlyph.NETWORK, HomepageGlyph.fromResourceName("ic_homepage_network"))
        assertEquals(HomepageGlyph.ACCESSIBILITY, HomepageGlyph.fromResourceName("ic_homepage_accessibility"))
        assertNull(HomepageGlyph.fromResourceName("R.drawable.wifi"))
        assertEquals(HomepageGlyph.entries.size, HomeCatalog.glyphs.size)
    }

    @Test fun opaqueColorsAreParsedWithoutAndroidRuntime() {
        assertEquals(0xffa8c7fa.toInt(), RowStyle.parseColor("#A8C7FA"))
        assertEquals(0xff000000.toInt(), RowStyle.parseColor("#000000"))
        assertNull(RowStyle.parseColor(""))
        assertNull(RowStyle.parseColor("#1234"))
    }

    @Test fun catalogIndexPreservesKeys() {
        assertEquals(HomeCatalog.groups.map { it.key }, HomeCatalog.groupsByKey.keys.toList())
        assertEquals(HomeCatalog.groups.flatMap { it.rows }.size, HomeCatalog.rowsByKey.size)
        assertEquals("Personalize", HomeCatalog.rowsByKey.getValue("personalize").label)
    }

    @Test fun hostClassResolverUsesProvidedLoader() {
        val loader = javaClass.classLoader!!
        val resolver = HostClasses(loader)
        val name = javaClass.name
        assertSame(javaClass, resolver.resolve(name))
        assertSame(resolver.resolve(name), resolver.resolve(name))
    }
}
