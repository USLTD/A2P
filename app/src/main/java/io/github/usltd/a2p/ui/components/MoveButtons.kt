package io.github.usltd.a2p.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
internal fun MoveButtons(index: Int, size: Int, enabled: Boolean = true, move: (Int) -> Unit) {
    TextButton(enabled = enabled && index > 0, onClick = { move(-1) }, contentPadding = PaddingValues(4.dp)) { Text("↑") }
    TextButton(enabled = enabled && index < size - 1, onClick = { move(1) }, contentPadding = PaddingValues(4.dp)) { Text("↓") }
}
