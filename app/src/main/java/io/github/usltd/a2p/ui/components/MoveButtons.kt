package io.github.usltd.a2p.ui.components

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
internal fun MoveButtons(index: Int, size: Int, enabled: Boolean = true, move: (Int) -> Unit) {
    TextButton(enabled = enabled && index > 0, onClick = { move(-1) }, contentPadding = PaddingValues(4.dp)) { Text("↑") }
    TextButton(enabled = enabled && index < size - 1, onClick = { move(1) }, contentPadding = PaddingValues(4.dp)) { Text("↓") }
}
