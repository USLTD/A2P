package io.github.usltd.a2p.data.backup

import io.github.usltd.a2p.core.config.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

@Serializable
private data class BackupDocument(val schema: Int, val flags: Map<String, Boolean>, val layout: JsonObject? = null)

/** Schema 2 contains restoration flags only. Schema 1 imports preserve supported flags, not retired appearance overrides. */
internal object BackupCodec {
    const val MAX_BYTES = 65536
    private val json = Json { prettyPrint = true }
    private val legacyKeys = setOf("account_order", "center_icons", "hide_avatar", "device_details")
    fun encode(config: Config): String = json.encodeToString(BackupDocument.serializer(),
        BackupDocument(2, Feature.entries.associate { it.key to config[it] }))

    fun decode(raw: String): Config {
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { "Configuration file is too large" }
        val doc = json.decodeFromString(BackupDocument.serializer(), raw)
        val current = Feature.entries.map { it.key }.toSet()
        val beforeChips = current - Feature.NATIVE_CHIPS.key
        when (doc.schema) {
            1 -> {
                val legacy = beforeChips + legacyKeys
                val beforeQs = legacy - Feature.QS_SHADE.key
                require(doc.layout != null && doc.flags.keys in setOf(legacy, beforeQs, beforeQs - Feature.VOLUME.key)) {
                    "Invalid legacy configuration"
                }
            }
            2 -> require(doc.layout == null && doc.flags.keys in setOf(current, beforeChips)) { "Invalid configuration" }
            else -> error("Unsupported backup version")
        }
        return Config(Feature.entries.associateWith { doc.flags[it.key] ?: it.default })
    }
}
