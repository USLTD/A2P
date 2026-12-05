package io.github.usltd.a2p.ui.screens.homepage

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.HomeCatalog
import io.github.usltd.a2p.core.config.HomeLayout
import io.github.usltd.a2p.core.config.RowStyle
import io.github.usltd.a2p.core.config.completeOrder
import io.github.usltd.a2p.core.config.shift
import io.github.usltd.a2p.ui.components.GlyphButton
import io.github.usltd.a2p.ui.components.Issue
import io.github.usltd.a2p.ui.components.Page
import io.github.usltd.a2p.ui.components.RowIcon
import io.github.usltd.a2p.ui.components.ToneCard
import io.github.usltd.a2p.ui.screens.homepage.components.StyleDialog
import io.github.usltd.a2p.ui.theme.PreferenceShapes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableColumn

@Composable
internal fun HomepageEditorScreen(initial: HomeLayout, accountFirst: Boolean, enabled: Boolean, onBack: () -> Unit, onSave: suspend (HomeLayout) -> Unit) {
    val layoutSaver = Saver<HomeLayout, String>(save = { it.encode() }, restore = { HomeLayout.decode(it) })
    var baseline by rememberSaveable(stateSaver = layoutSaver) { mutableStateOf(initial) }
    var draft by rememberSaveable(stateSaver = layoutSaver) { mutableStateOf(baseline) }
    var expanded by rememberSaveable { mutableStateOf<String?>("top_level_connectivity_category") }
    var styleKey by rememberSaveable { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf("") }
    var discard by rememberSaveable { mutableStateOf(false) }
    var reset by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val groupOrder = completeOrder(draft.groups, HomeCatalog.defaultGroups(accountFirst))
    val conflict = enabled && initial != baseline
    val editable = enabled && !saving && !conflict
    fun back() { if (saving) return; if (draft != baseline) discard = true else onBack() }
    BackHandler(enabled = styleKey == null && !discard && !reset) { back() }
    Page("Edit homepage layout", ::back, bottom = {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { reset = true }, enabled = editable, modifier = Modifier.weight(1f)) { Text("Reset") }
                    Button(onClick = {
                        val snapshot = draft; saving = true
                        scope.launch {
                            try { onSave(snapshot); onBack() }
                            catch (e: CancellationException) { throw e }
                            catch (e: Exception) { problem = e.message ?: "Unable to save" }
                            finally { saving = false }
                        }
                    }, enabled = editable && draft != baseline, modifier = Modifier.weight(1f)) { Text(if (saving) "Saving…" else "Save layout") }
                }
            }
        }
    }) {
        Text("Drag to reorder within groups.", style = MaterialTheme.typography.bodyMedium)
        if (!enabled) Issue("Layout editing unavailable")
        Issue(problem)
        if (conflict) ToneCard {
            Text("Saved layout changed")
            TextButton(onClick = { baseline = initial; draft = initial }) { Text("Reload saved layout") }
        }
        ReorderableColumn(list = groupOrder, onSettle = { from, to -> if (editable && from != to) draft = draft.copy(groups = moved(groupOrder, from, to)) }, verticalArrangement = Arrangement.spacedBy(12.dp)) { index, key, _ ->
            androidx.compose.runtime.key(key) {
                ReorderableItem {
                    val group = HomeCatalog.groups.first { it.key == key }
                    val rows = completeOrder(draft.rows[key].orEmpty(), group.rows.map { it.key })
                    Surface(shape = PreferenceShapes.Single, color = MaterialTheme.colorScheme.surfaceContainer) {
                        Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GlyphButton(R.drawable.drag, "Drag ${group.label}", editable, if (editable) Modifier.draggableHandle() else Modifier) {}
                                Column(Modifier.weight(1f)) {
                                    Text(group.label, style = MaterialTheme.typography.titleMedium)
                                    Text(if (group.rows.isEmpty()) "Settings-managed rows" else "${group.rows.size} categories", style = MaterialTheme.typography.bodySmall)
                                }
                                GlyphButton(if (expanded == key) R.drawable.collapse else R.drawable.expand, if (expanded == key) "Collapse ${group.label}" else "Expand ${group.label}") { expanded = if (expanded == key) null else key }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                GlyphButton(R.drawable.up, "Move ${group.label} up", editable && index > 0) { draft = draft.copy(groups = groupOrder.shift(key, -1)) }
                                GlyphButton(R.drawable.down, "Move ${group.label} down", editable && index < groupOrder.lastIndex) { draft = draft.copy(groups = groupOrder.shift(key, 1)) }
                            }
                            AnimatedVisibility(expanded == key) {
                                if (rows.isEmpty()) Text("Managed by Settings", Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                                else ReorderableColumn(list = rows, onSettle = { from, to -> if (editable && from != to) draft = draft.copy(rows = draft.rows + (key to moved(rows, from, to))) }, verticalArrangement = Arrangement.spacedBy(2.dp)) { rowIndex, rowKey, _ ->
                                    androidx.compose.runtime.key(rowKey) {
                                        ReorderableItem {
                                            val row = group.rows.first { it.key == rowKey }
                                            Surface(shape = PreferenceShapes.resolve(rowIndex, rows.size), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                                                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        GlyphButton(R.drawable.drag, "Drag ${row.label}", editable, if (editable) Modifier.draggableHandle() else Modifier) {}
                                                        RowIcon(row, draft.styles[rowKey] ?: RowStyle())
                                                        Column(Modifier.weight(1f)) {
                                                            Text(row.label, style = MaterialTheme.typography.bodyLarge)
                                                            if (rowKey in draft.styles) Text("Custom icon", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                                                            if (rowKey in optionalRows) Text("Optional", style = MaterialTheme.typography.bodySmall)
                                                        }
                                                        GlyphButton(R.drawable.palette, "Appearance: ${row.label}", editable) { styleKey = rowKey }
                                                    }
                                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                                        GlyphButton(R.drawable.up, "Move ${row.label} up", editable && rowIndex > 0) { draft = draft.copy(rows = draft.rows + (key to rows.shift(rowKey,-1))) }
                                                        GlyphButton(R.drawable.down, "Move ${row.label} down", editable && rowIndex < rows.lastIndex) { draft = draft.copy(rows = draft.rows + (key to rows.shift(rowKey,1))) }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (discard) AlertDialog(onDismissRequest = { discard = false }, title = { Text("Discard changes?") },  confirmButton = { TextButton(onClick = onBack) { Text("Discard") } }, dismissButton = { TextButton(onClick = { discard = false }) { Text("Keep editing") } })
    if (reset) AlertDialog(onDismissRequest = { reset = false }, title = { Text("Reset layout?") }, text = { Text("Restore default order and icons?") }, confirmButton = { TextButton(onClick = { draft = HomeLayout(); reset = false }) { Text("Reset") } }, dismissButton = { TextButton(onClick = { reset = false }) { Text("Cancel") } })
    styleKey?.let { k -> HomeCatalog.groups.flatMap { it.rows }.firstOrNull { it.key == k }?.let { row ->
        StyleDialog(row, draft.styles[k] ?: RowStyle(), onClose = { styleKey = null }) { style ->
            draft = draft.copy(styles = if (style == RowStyle()) draft.styles - k else draft.styles + (k to style)); styleKey = null
        }
    } }
}
private val optionalRows = setOf("top_level_priority_modes", "top_level_communal", "top_level_safety_center", "top_level_security", "top_level_privacy", "top_level_supervision", "top_level_support", "personalize")
