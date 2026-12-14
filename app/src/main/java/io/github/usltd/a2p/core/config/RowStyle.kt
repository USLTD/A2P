package io.github.usltd.a2p.core.config

import androidx.annotation.ColorInt

internal data class RowStyle(val glyph: String = "", val background: String = "", val foreground: String = "") {
    val selectedGlyph: HomepageGlyph? get() = HomepageGlyph.fromResourceName(glyph)
    fun valid() = selectedGlyph != null && validHex(background) && validHex(foreground)

    companion object {
        private val HEX_COLOR = Regex("#[0-9a-fA-F]{6}")
        fun validHex(value: String): Boolean = value.isEmpty() || HEX_COLOR.matches(value)

        @ColorInt
        fun parseColor(value: String): Int? =
            if (value.isEmpty() || !validHex(value)) null
            else 0xff000000.toInt() or value.substring(1).toInt(16)
    }
}
