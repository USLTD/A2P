package io.github.usltd.a2p.data.backup

import io.github.usltd.a2p.core.config.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

@Serializable
private data class BackupDocument(val schema: Int, val flags: Map<String, Boolean>, val layout: JsonObject)

/** Export wrapper only; the YukiHook home_layout_v1 format is unchanged. */
internal object BackupCodec {
    const val MAX_BYTES = 65536
    private val json = Json { prettyPrint = true }
    fun encode(config: Config): String = json.encodeToString(BackupDocument.serializer(), BackupDocument(1,
        Feature.entries.associate { it.key to config[it] }, Json.parseToJsonElement(config.layout.encode()).jsonObject))
    fun decode(raw: String): Config {
        require(raw.toByteArray(Charsets.UTF_8).size <= MAX_BYTES) { "Configuration file is too large" }
        val doc = json.decodeFromString(BackupDocument.serializer(), raw)
        require(doc.schema == 1) { "Unsupported backup version" }
        val currentKeys = Feature.entries.map { it.key }.toSet()
        val previousKeys = currentKeys - Feature.QS_SHADE.key
        require(doc.flags.keys == currentKeys || doc.flags.keys == previousKeys ||
            doc.flags.keys == previousKeys - Feature.VOLUME.key) {
            "Invalid feature keys"
        }
        val migrated = HomeLayout.migrateLegacyKeys(doc.layout.toString())
        val layout = HomeLayout.decode(migrated)
        require(Json.parseToJsonElement(layout.encode()) == Json.parseToJsonElement(migrated)) { "Invalid or unsupported layout" }
        return Config(Feature.entries.associateWith { doc.flags[it.key] ?: it.default }, layout)
    }
}
