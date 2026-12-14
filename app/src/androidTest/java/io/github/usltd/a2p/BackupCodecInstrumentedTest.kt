package io.github.usltd.a2p

import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.data.backup.BackupCodec
import org.junit.Assert.*
import kotlinx.serialization.json.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupCodecInstrumentedTest {
    private val flags = Feature.entries.associateWith { it.default }
    @Test fun roundTripExistingConfiguration() {
        val group = HomeCatalog.groups[1]
        val row = group.rows[0]
        val layout = HomeLayout(groups = listOf(group.key), rows = mapOf(group.key to group.rows.map { it.key }.reversed()), styles = mapOf(row.key to RowStyle("ic_homepage_network", "#A8C7FA", "#17417B")))
        val config = Config(flags + (Feature.HOME to false), layout)
        assertEquals(config, BackupCodec.decode(BackupCodec.encode(config)))
    }
    @Test fun importsPreviousSystemUiBackupsWithoutEnablingNewOptions() {
        val document = Json.parseToJsonElement(BackupCodec.encode(Config(flags))).jsonObject
        val originalFlags = document.getValue("flags").jsonObject
        val historical = listOf(
            setOf(Feature.STANDARD_RESTART.key),
            setOf(Feature.STANDARD_RESTART.key, Feature.QS_SHADE.key),
            setOf(Feature.STANDARD_RESTART.key, Feature.QS_SHADE.key, Feature.VOLUME.key),
        )
        historical.forEach { removed ->
            val oldFlags = JsonObject(originalFlags.filterKeys { it !in removed })
            val old = JsonObject(document + ("flags" to oldFlags))
            val restored = BackupCodec.decode(old.toString())
            assertFalse(restored[Feature.STANDARD_RESTART])
            assertEquals(Config(flags), restored)
        }
    }

    @Test fun rejectsUnknownSchema() {
        val raw = BackupCodec.encode(Config(flags)).replace("\"schema\": 1", "\"schema\": 2")
        assertTrue(runCatching { BackupCodec.decode(raw) }.isFailure)
    }
    @Test fun rejectsInvalidLayoutAndFlags() {
        val group = HomeCatalog.groups[1]
        val raw = BackupCodec.encode(Config(flags, HomeLayout(groups = listOf(group.key))))
        assertTrue(runCatching { BackupCodec.decode(raw.replace(group.key, "unknown_group")) }.isFailure)
        assertTrue(runCatching { BackupCodec.decode(raw.replace("\"homepage\"", "\"unknown_flag\"")) }.isFailure)
    }
    @Test fun rejectsOversize() {
        assertTrue(runCatching { BackupCodec.decode("x".repeat(BackupCodec.MAX_BYTES + 1)) }.isFailure)
    }
}
