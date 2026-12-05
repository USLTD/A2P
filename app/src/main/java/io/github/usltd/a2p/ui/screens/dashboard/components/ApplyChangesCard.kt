package io.github.usltd.a2p.ui.screens.dashboard.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.core.config.*
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext

@Composable
internal fun ApplyChangesCard(changed: Boolean) {
    val context = LocalContext.current
Card {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(if (changed) "Configuration saved. Restart the Settings process to apply it." else "Hooks read configuration when the Settings process starts.")
        Text("su -c 'am force-stop com.android.settings'", style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Restart Settings", "su -c 'am force-stop com.android.settings'"))
            }) { Text("Copy command") }
            Button(onClick = { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }) { Text("Open Settings") }
        }
        Text("Opening Settings does not force-stop it. Use the command in Termux first, or reboot.", style = MaterialTheme.typography.bodySmall)
    }
}

}
