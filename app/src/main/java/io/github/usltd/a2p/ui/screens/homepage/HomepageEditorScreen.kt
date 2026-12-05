package io.github.usltd.a2p.ui.screens.homepage

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.ui.components.MoveButtons
import io.github.usltd.a2p.ui.screens.homepage.components.StyleDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomepageEditorScreen(initial: HomeLayout, accountFirst: Boolean, enabled: Boolean, onBack: () -> Unit, onSave: suspend (HomeLayout) -> Unit) {
    var draft by rememberSaveable(initial, stateSaver = Saver<HomeLayout, String>(save = { it.encode() }, restore = { HomeLayout.decode(it) })) { mutableStateOf(initial) }
    val coroutineScope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf<String?>(null) }
    var styleRow by remember { mutableStateOf<HomeRow?>(null) }
    var problem by remember { mutableStateOf("") }
    var discard by remember { mutableStateOf(false) }
    fun back() { if (saving) return; if (draft != initial) discard = true else onBack() }
    BackHandler { back() }
    val groupOrder = completeOrder(draft.groups, HomeCatalog.defaultGroups(accountFirst))
    Scaffold(topBar = { TopAppBar(title = { Text("Homepage editor") }, navigationIcon = { TextButton(onClick = { back() }) { Text("Back") } }) }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Move groups and rows with the arrows. Edit individual icons with Style. The original Settings controller decides which optional rows are visible. Custom group ordering overrides the Google-account ordering switch.")
            if (!enabled) Text("Framework, scope or native homepage unavailable. Saving disabled.", color = MaterialTheme.colorScheme.error)
            if (problem.isNotEmpty()) Text(problem, color = MaterialTheme.colorScheme.error)
            groupOrder.forEachIndexed { index, key ->
                val group = HomeCatalog.groups.first { it.key == key }
                Card {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { expanded = if (expanded == key) null else key }, modifier = Modifier.weight(1f)) { Text(group.label + if (expanded == key) " ▴" else " ▾") }
                            MoveButtons(index, groupOrder.size, !saving) { d -> draft = draft.copy(groups = groupOrder.shift(key,d)) }
                        }
                        if (expanded == key) {
                            if (group.rows.isEmpty()) Text("Google-supplied rows are managed by Settings; only the group can be moved.", style = MaterialTheme.typography.bodySmall)
                            val rows = completeOrder(draft.rows[key].orEmpty(), group.rows.map { it.key })
                            rows.forEachIndexed { i, rowKey ->
                                val r = group.rows.first { it.key == rowKey }
                                HorizontalDivider()
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(r.label, style = MaterialTheme.typography.bodyMedium)
                                        TextButton(enabled = !saving, onClick = { styleRow = r }) { Text(if (rowKey in draft.styles) "Style • customized" else "Style") }
                                    }
                                    MoveButtons(i, rows.size, !saving) { d -> draft = draft.copy(rows = draft.rows + (key to rows.shift(rowKey,d))) }
                                }
                            }
                        }
                    }
                }
            }
            OutlinedButton(enabled = !saving, onClick = { draft = HomeLayout() }, modifier = Modifier.fillMaxWidth()) { Text("Reset ordering and icons") }
            Button(enabled = enabled && !saving, onClick = {
                val snapshot = draft
                saving = true
                coroutineScope.launch {
                    try { onSave(snapshot); onBack() }
                    catch (e: CancellationException) { throw e }
                    catch (e: Exception) { problem = e.message ?: "Unable to save" }
                    finally { saving = false }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text(if (saving) "Saving…" else "Save layout") }
            Text("Restart Settings to apply. Existing actions, dynamic summaries and restricted rows remain controlled by AxionOS.", style = MaterialTheme.typography.bodySmall)
        }
    }
    if (discard) AlertDialog(onDismissRequest = { discard = false }, title = { Text("Discard changes?") }, confirmButton = { TextButton(onClick = onBack) { Text("Discard") } }, dismissButton = { TextButton(onClick = { discard = false }) { Text("Keep editing") } })
    styleRow?.let { row ->
        StyleDialog(row.label, draft.styles[row.key] ?: RowStyle(), onClose = { styleRow = null }) { style ->
            draft = draft.copy(styles = if (style == RowStyle()) draft.styles - row.key else draft.styles + (row.key to style)); styleRow = null
        }
    }
}
