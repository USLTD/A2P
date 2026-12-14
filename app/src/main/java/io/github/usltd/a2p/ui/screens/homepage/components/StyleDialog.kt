package io.github.usltd.a2p.ui.screens.homepage.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.HomepageGlyph
import io.github.usltd.a2p.core.config.HomeRow
import io.github.usltd.a2p.core.config.RowStyle
import io.github.usltd.a2p.ui.components.CategoryIcon
import io.github.usltd.a2p.ui.components.Glyph
import io.github.usltd.a2p.ui.components.RowIcon
import io.github.usltd.a2p.ui.components.SectionHeader
import io.github.usltd.a2p.ui.components.ToneCard
import io.github.usltd.a2p.ui.components.customGlyph
import io.github.usltd.a2p.ui.components.rowGlyph
import io.github.usltd.a2p.ui.theme.DarkColors
import io.github.usltd.a2p.ui.theme.LightColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StyleDialog(row: HomeRow, initial: RowStyle, dynamicColor: Boolean, onClose: () -> Unit, onSave: (RowStyle) -> Unit) {
    var glyph by rememberSaveable(row.key) { mutableStateOf(initial.glyph) }
    var bg by rememberSaveable(row.key) { mutableStateOf(initial.background) }
    var fg by rememberSaveable(row.key) { mutableStateOf(initial.foreground) }
    var darkPreview by rememberSaveable { mutableStateOf(false) }
    var previewTheme by rememberSaveable { mutableStateOf(false) }
    val style = RowStyle(glyph, bg, fg)
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Row appearance", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                TextButton(onClick = { glyph = ""; bg = ""; fg = "" }) { Text("Reset") }
            }
            SectionHeader("Preview")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !previewTheme, onClick = { previewTheme = false }, label = { Text("Current") })
                FilterChip(selected = previewTheme && !darkPreview, onClick = { previewTheme = true; darkPreview = false }, label = { Text("Light") })
                FilterChip(selected = previewTheme && darkPreview, onClick = { previewTheme = true; darkPreview = true }, label = { Text("Dark") })
            }
            val previewColors = when {
                !previewTheme -> MaterialTheme.colorScheme
                dynamicColor && darkPreview -> dynamicDarkColorScheme(context)
                dynamicColor -> dynamicLightColorScheme(context)
                darkPreview -> DarkColors
                else -> LightColors
            }
            MaterialTheme(colorScheme = previewColors) {
                ToneCard { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    RowIcon(row, style); Text(row.label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                } }
            }
            SectionHeader("Icon")
            HomepageGlyph.entries.chunked(3).forEach { entries ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    entries.forEach { entry ->
                        val selected = glyph == entry.resourceName
                        Surface(Modifier.weight(1f).selectable(selected, role = Role.RadioButton, onClick = { glyph = entry.resourceName }), color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.medium) {
                            Column(Modifier.padding(8.dp).heightIn(min = 60.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Glyph(customGlyph(entry, rowGlyph(row.key))); Text(entry.label, style = MaterialTheme.typography.labelSmall)
                                if (selected) Glyph(R.drawable.check, "Selected", Modifier.size(16.dp))
                            }
                        }
                    }
                    repeat(3 - entries.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            SectionHeader("Color presets")
            OutlinedButton(onClick = { bg = ""; fg = "" }, modifier = Modifier.fillMaxWidth()) { Text("Dynamic colors") }
            presets.chunked(3).forEach { entries -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { entries.forEach { (name, background, foreground) ->
                val selected = bg.equals(background, true) && fg.equals(foreground, true)
                Surface(Modifier.weight(1f).selectable(selected, role = Role.RadioButton, onClick = { bg = background; fg = foreground }), color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.medium) {
                    Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        CategoryIcon(if (selected) R.drawable.check else customGlyph(HomepageGlyph.fromResourceName(glyph) ?: HomepageGlyph.ORIGINAL, rowGlyph(row.key)), Color(
                            background.toColorInt()), Color(foreground.toColorInt()))
                        Text(name, style = MaterialTheme.typography.labelMedium)
                    }
                }
            } } }
            OutlinedTextField(bg, { bg = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Background (#RRGGBB)") }, singleLine = true, textStyle = TextStyle(fontFamily = FontFamily.Monospace), isError = !RowStyle.validHex(bg), supportingText = { Text(if (RowStyle.validHex(bg)) "Blank = default" else "Invalid hex color") })
            OutlinedTextField(fg, { fg = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Foreground (#RRGGBB)") }, singleLine = true, textStyle = TextStyle(fontFamily = FontFamily.Monospace), isError = !RowStyle.validHex(fg), supportingText = { Text(if (RowStyle.validHex(fg)) "Blank = default" else "Invalid hex color") })
            Text("Custom colors apply to both themes.", style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(onClick = { onSave(style) }, enabled = style.valid(), modifier = Modifier.weight(1f)) { Text("Save") }
            }
        }
    }
}
private val presets = listOf(Triple("Blue", "#A8C7FA", "#17417B"), Triple("Teal", "#A6E5DD", "#004F49"), Triple("Peach", "#FFBF9E", "#783500"), Triple("Pink", "#F8B5DC", "#762452"), Triple("Green", "#B5E4A5", "#235219"), Triple("Gray", "#D3D7E0", "#41454F"))
