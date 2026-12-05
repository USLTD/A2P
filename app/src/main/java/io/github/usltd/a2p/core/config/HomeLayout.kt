package io.github.usltd.a2p.core.config

import org.json.JSONObject
import org.json.JSONArray

internal data class HomeLayout(val groups: List<String> = emptyList(), val rows: Map<String,List<String>> = emptyMap(), val styles: Map<String,RowStyle> = emptyMap()) {
    fun encode(): String = JSONObject().apply {
        put("groups", JSONArray(groups)); put("rows", JSONObject().apply { rows.forEach { [k,v] -> put(k, JSONArray(v)) } }); put("styles", JSONObject().apply { styles.forEach { [k,v] -> put(k, JSONObject().apply { put("glyph",v.glyph); put("background",v.background); put("foreground",v.foreground) }) } })
    }.toString()
    companion object {
        const val KEY = "home_layout_v1"
        fun decode(raw: String): HomeLayout {
            if (raw.isEmpty() || raw.length > 32768) return HomeLayout()
            return runCatching {
                val obj = JSONObject(raw)
                fun keys(a: JSONArray?, allowed: Set<String>): List<String> = if (a == null || a.length() > 128) emptyList() else (0 until a.length()).map { a.optString(it) }.filter { it in allowed }.distinct()
                val groups = keys(obj.optJSONArray("groups"), HomeCatalog.groups.map { it.key }.toSet())
                val rs = obj.optJSONObject("rows")
                val rows = HomeCatalog.groups.mapNotNull { g -> keys(rs?.optJSONArray(g.key), g.rows.map { it.key }.toSet()).takeIf { it.isNotEmpty() }?.let { g.key to it } }.toMap()
                val ss = obj.optJSONObject("styles")
                val styles = HomeCatalog.rowKeys.mapNotNull { k -> ss?.optJSONObject(k)?.let { RowStyle(it.optString("glyph"),it.optString("background"),it.optString("foreground")) }?.takeIf { it.valid() && it != RowStyle() }?.let { k to it } }.toMap()
                HomeLayout(groups, rows, styles)
            }.getOrElse { HomeLayout() }
        }
    }
}
