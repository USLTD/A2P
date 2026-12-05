package io.github.usltd.a2p.ui.screens.dashboard.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.core.config.*

@Composable
internal fun FrameworkStatusCard(ready: Boolean, framework: String, scope: Boolean, service: Boolean, onRefresh: () -> Unit, onRequestScope: () -> Unit) {
Card(colors = CardDefaults.cardColors(containerColor = if (ready) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(if (ready) "Framework connected" else "Setup required", style = MaterialTheme.typography.titleLarge)
        Text(framework, style = MaterialTheme.typography.bodyMedium)
        Text(if (scope) "Settings scope selected" else "Enable the module and select Settings in your Xposed manager.")
        Text("YukiHook 1.5.1 · Connection and scope do not prove that the hooks ran successfully.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { onRefresh() }) { Text("Refresh status") }
        if (service && !scope) OutlinedButton(onClick = {
            onRequestScope()
        }) { Text("Request Settings scope") }
    }
}

}
