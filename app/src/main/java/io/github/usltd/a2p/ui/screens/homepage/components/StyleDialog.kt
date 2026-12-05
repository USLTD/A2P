package io.github.usltd.a2p.ui.screens.homepage.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.core.config.*

@Composable
internal fun StyleDialog(label: String, initial: RowStyle, onClose: () -> Unit, onSave: (RowStyle) -> Unit) {
    var glyph by remember { mutableStateOf(initial.glyph) }
    var bg by remember { mutableStateOf(initial.background) }
    var fg by remember { mutableStateOf(initial.foreground) }
    var menu by remember { mutableStateOf(false) }
    val valid = RowStyle(glyph,bg,fg).valid()
    AlertDialog(onDismissRequest = onClose, title = { Text(label) }, text = {
        Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Icon only. Leave a color blank to preserve its native dynamic color. Fixed hex colors apply to light and dark modes.")
            Box {
                OutlinedButton(onClick = { menu = true }) { Text("Glyph: ${HomeCatalog.glyphs[glyph] ?: "Original"}") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    HomeCatalog.glyphs.forEach { (key,name) -> DropdownMenuItem(text = { Text(name) }, onClick = { glyph = key; menu = false }) }
                }
            }
            listOf(Triple("Blue", "#A8C7FA", "#17417B"), Triple("Teal", "#A6E5DD", "#004F49"), Triple("Peach", "#FFBF9E", "#783500"), Triple("Pink", "#F8B5DC", "#762452"), Triple("Green", "#B5E4A5", "#235219"), Triple("Gray", "#D3D7E0", "#41454F")).chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { pair.forEach { (name,b,f) -> OutlinedButton(onClick = { bg = b; fg = f }, modifier = Modifier.weight(1f)) { Box(Modifier.size(16.dp).background(Color(android.graphics.Color.parseColor(b)), CircleShape)); Spacer(Modifier.width(6.dp)); Text(name) } } }
            }
            OutlinedTextField(bg, { bg = it }, label = { Text("Background #RRGGBB") }, singleLine = true, isError = !RowStyle.validHex(bg))
            OutlinedTextField(fg, { fg = it }, label = { Text("Foreground #RRGGBB") }, singleLine = true, isError = !RowStyle.validHex(fg))
            TextButton(onClick = { glyph = ""; bg = ""; fg = "" }) { Text("Use native icon and colors") }
        }
    }, confirmButton = { TextButton(enabled = valid, onClick = { onSave(RowStyle(glyph,bg,fg)) }) { Text("Save") } }, dismissButton = { TextButton(onClick = onClose) { Text("Cancel") } })
}
