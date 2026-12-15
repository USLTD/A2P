package io.github.usltd.a2p

import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.data.backup.BackupCodec
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupCodecInstrumentedTest {
    @Test fun roundTripRestorationConfiguration() {
        val config = Config(Feature.entries.associateWith { it.default } + (Feature.HOME to false))
        assertEquals(config, BackupCodec.decode(BackupCodec.encode(config)))
    }
}
