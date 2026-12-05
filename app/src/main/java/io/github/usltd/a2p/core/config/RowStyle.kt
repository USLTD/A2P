package io.github.usltd.a2p.core.config

internal data class RowStyle(val glyph: String = "", val background: String = "", val foreground: String = "") {
    fun valid() = glyph in HomeCatalog.glyphs && validHex(background) && validHex(foreground)
    companion object { fun validHex(value: String) = value.isEmpty() || Regex("#[0-9a-fA-F]{6}").matches(value) }
}
