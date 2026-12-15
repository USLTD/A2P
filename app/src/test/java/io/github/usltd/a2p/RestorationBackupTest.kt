package io.github.usltd.a2p

import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.data.backup.BackupCodec
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class RestorationBackupTest {
    private val flags = Feature.entries.associateWith { it.default }
    private val config = Config(flags + (Feature.HOME to false) + (Feature.VOLUME to true))
    @Test fun currentBackupRoundTripsWithoutLayout() {
        val raw = BackupCodec.encode(config)
        assertFalse(raw.contains("\"layout\""))
        assertFalse(raw.contains("center_icons"))
        assertEquals(config, BackupCodec.decode(raw))
    }
    @Test fun legacyStylesAndOrdersDoNotAffectRestoration() {
        val current = Json.parseToJsonElement(BackupCodec.encode(config)).jsonObject
        val legacyFlags = current.getValue("flags").jsonObject - Feature.NATIVE_CHIPS.key + mapOf(
            "account_order" to JsonPrimitive(false), "center_icons" to JsonPrimitive(false),
            "hide_avatar" to JsonPrimitive(false), "device_details" to JsonPrimitive(false)
        )
        val old = JsonObject(mapOf(
            "schema" to JsonPrimitive(1),
            "flags" to JsonObject(legacyFlags),
            "layout" to Json.parseToJsonElement("""{"groups":["top_level_support_category"],"rows":{},"styles":{"personalize":{"glyph":"ic_homepage_network","background":"#ff0000","foreground":""}}}""")
        ))
        assertEquals(config, BackupCodec.decode(old.toString()))
        assertFalse(BackupCodec.encode(BackupCodec.decode(old.toString())).contains("styles"))
        val earlier = JsonObject(old + ("flags" to JsonObject(legacyFlags - "native_volume" - "native_qs_shade")))
        assertFalse(BackupCodec.decode(earlier.toString())[Feature.VOLUME])
        assertFalse(BackupCodec.decode(earlier.toString())[Feature.QS_SHADE])
    }
    @Test fun previousFlagOnlyBackupDefaultsNativeChipsOff() {
        val doc = Json.parseToJsonElement(BackupCodec.encode(config)).jsonObject
        val oldFlags = doc.getValue("flags").jsonObject - Feature.NATIVE_CHIPS.key
        val old = JsonObject(doc + ("flags" to JsonObject(oldFlags)))
        val restored = BackupCodec.decode(old.toString())
        assertEquals(config, restored)
        assertFalse(restored[Feature.NATIVE_CHIPS])
    }

    @Test fun rejectsUnknownSchemaAndKeys() {
        val raw = BackupCodec.encode(config)
        assertTrue(runCatching { BackupCodec.decode(raw.replace("\"schema\": 2", "\"schema\": 3")) }.isFailure)
        assertTrue(runCatching { BackupCodec.decode(raw.replace("\"homepage\"", "\"unknown\"")) }.isFailure)
        assertTrue(runCatching { BackupCodec.decode("x".repeat(BackupCodec.MAX_BYTES + 1)) }.isFailure)
    }
}
