package io.github.usltd.a2p.ui.screens.homepage

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.ui.components.*
import io.github.usltd.a2p.ui.screens.homepage.components.HomepagePreview
import io.github.usltd.a2p.ui.screens.homepage.components.StyleDialog
import io.github.usltd.a2p.ui.theme.PreferenceShapes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import sh.calvin.reorderable.ReorderableColumn

@Composable
internal fun HomepageEditorScreen(
    initial: HomeLayout, accountFirst: Boolean, personalize: Boolean, dynamicColor: Boolean,
    enabled: Boolean, onBack: () -> Unit, onSave: suspend (HomeLayout) -> Unit
) {
    val layoutSaver = Saver<HomeLayout, String>(save = { it.encode() }, restore = { HomeLayout.decode(it) })
    var baseline by rememberSaveable(stateSaver = layoutSaver) { mutableStateOf(initial) }
    var draft by rememberSaveable(stateSaver = layoutSaver) { mutableStateOf(baseline) }
    var groupKey by rememberSaveable { mutableStateOf<String?>(null) }
    var preview by rememberSaveable { mutableStateOf(false) }
    var styleKey by rememberSaveable { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf("") }
    var discard by rememberSaveable { mutableStateOf(false) }
    var reset by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val group = groupKey?.let(HomeCatalog.groupsByKey::get)
    val conflict = enabled && initial != baseline
    val editable = enabled && !saving && !conflict
    val dirty = draft != baseline
    LaunchedEffect(initial, enabled) {
        if (enabled && draft == baseline && initial != baseline) {
            baseline = initial; draft = initial
        }
    }
    fun back() {
        if (saving) return
        when {
            preview -> preview = false
            groupKey != null -> groupKey = null
            dirty -> discard = true
            else -> onBack()
        }
    }
    BackHandler(enabled = styleKey == null && !discard && !reset) { back() }
    val saveError = stringResource(R.string.home_save_error)
    Page(
        if (preview) stringResource(R.string.preview_title) else group?.label ?: stringResource(R.string.edit_layout),
        ::back,
        actions = {
            TextButton(onClick = { preview = !preview }, enabled = !saving) {
                Text(stringResource(if (preview) R.string.edit_layout else R.string.preview_title))
            }
        },
        bottom = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { reset = true }, enabled = editable && draft != HomeLayout(),
                        modifier = Modifier.weight(1f)) { Text(stringResource(R.string.action_reset)) }
                    Button(onClick = {
                        val snapshot = draft
                        saving = true
                        scope.launch {
                            try { onSave(snapshot); onBack() }
                            catch (e: CancellationException) { throw e }
                            catch (e: Exception) { problem = e.message ?: saveError }
                            finally { saving = false }
                        }
                    }, enabled = editable && dirty, modifier = Modifier.weight(1f)) {
                        Text(stringResource(if (saving) R.string.home_saving else R.string.home_save))
                    }
                }
            }
        }
    ) {
        if (!enabled) Issue(stringResource(R.string.configuration_unavailable))
        if (dirty && !saving) Text(stringResource(R.string.home_unsaved), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Issue(problem)
        if (conflict) ToneCard {
            Text(stringResource(R.string.home_layout_changed))
            TextButton(onClick = { baseline = initial; draft = initial }) { Text(stringResource(R.string.home_reload)) }
        }
        if (preview) {
            HomepagePreview(draft, accountFirst, personalize, true)
            TextButton(onClick = { preview = false }) { Text(stringResource(R.string.edit_layout)) }
        } else if (group == null) {
            Text(stringResource(R.string.home_groups), style = MaterialTheme.typography.titleMedium)
            val order = HomepageLayoutPolicy.groups(draft, accountFirst)
            ReorderableColumn(list = order, onSettle = { from, to ->
                if (editable && from != to) draft = HomepageLayoutPolicy.moveGroups(draft, moved(order, from, to), accountFirst)
            }, verticalArrangement = Arrangement.spacedBy(2.dp)) { index, key, _ ->
                androidx.compose.runtime.key(key) {
                    ReorderableItem {
                        val item = HomeCatalog.groupsByKey.getValue(key)
                        val rows = HomepageLayoutPolicy.rows(draft, item, personalize)
                        Surface(shape = PreferenceShapes.resolve(index, order.size), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                GlyphButton(R.drawable.drag, stringResource(R.string.home_drag, item.label), editable,
                                    if (editable) Modifier.draggableHandle() else Modifier) {}
                                Column(Modifier.weight(1f).clickable(enabled = rows.isNotEmpty()) { groupKey = key }.padding(vertical = 12.dp)) {
                                    Text(item.label, style = MaterialTheme.typography.titleMedium)
                                    if (rows.isEmpty()) Text(stringResource(R.string.home_managed), style = MaterialTheme.typography.bodySmall)
                                    else Text(stringResource(R.string.home_edit_rows), style = MaterialTheme.typography.bodySmall)
                                }
                                if (rows.isNotEmpty()) GlyphButton(R.drawable.forward, stringResource(R.string.home_open_group, item.label)) { groupKey = key }
                                OrderMenu(item.label, editable, index, order.size,
                                    up = { draft = HomepageLayoutPolicy.moveGroups(draft, order.shift(key, -1), accountFirst) },
                                    down = { draft = HomepageLayoutPolicy.moveGroups(draft, order.shift(key, 1), accountFirst) })
                            }
                        }
                    }
                }
            }
        } else {
            val rows = HomepageLayoutPolicy.rows(draft, group, personalize)
            TextButton(onClick = { groupKey = null }) { Text(stringResource(R.string.home_groups)) }
            key(group.key) {
                ReorderableColumn(list = rows, onSettle = { from, to ->
                    if (editable && from != to) draft = HomepageLayoutPolicy.moveRows(draft, group, moved(rows, from, to), personalize)
                }, verticalArrangement = Arrangement.spacedBy(2.dp)) { index, rowKey, _ ->
                    androidx.compose.runtime.key(rowKey) {
                        ReorderableItem {
                            val row = HomeCatalog.rowsByKey.getValue(rowKey)
                            Surface(shape = PreferenceShapes.resolve(index, rows.size), color = MaterialTheme.colorScheme.surfaceContainer) {
                                Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    GlyphButton(R.drawable.drag, stringResource(R.string.home_drag, row.label), editable,
                                        if (editable) Modifier.draggableHandle() else Modifier) {}
                                    RowIcon(row, draft.styles[rowKey] ?: RowStyle())
                                    Column(Modifier.weight(1f).clickable(enabled = editable) { styleKey = rowKey }.padding(8.dp)) {
                                        Text(row.label, style = MaterialTheme.typography.titleMedium)
                                        if (rowKey in draft.styles) Text(stringResource(R.string.home_custom_icon), style = MaterialTheme.typography.bodySmall)
                                    }
                                    OrderMenu(row.label, editable, index, rows.size,
                                        up = { draft = HomepageLayoutPolicy.moveRows(draft, group, rows.shift(rowKey, -1), personalize) },
                                        down = { draft = HomepageLayoutPolicy.moveRows(draft, group, rows.shift(rowKey, 1), personalize) },
                                        appearance = { styleKey = rowKey })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (discard) AlertDialog(onDismissRequest = { discard = false },
        title = { Text(stringResource(R.string.home_discard_title)) },
        confirmButton = { TextButton(onClick = onBack) { Text(stringResource(R.string.home_discard)) } },
        dismissButton = { TextButton(onClick = { discard = false }) { Text(stringResource(R.string.home_keep_editing)) } })
    if (reset) AlertDialog(onDismissRequest = { reset = false },
        title = { Text(stringResource(R.string.reset_order_icons)) },
        confirmButton = { TextButton(onClick = { draft = HomeLayout(); reset = false }) { Text(stringResource(R.string.action_reset)) } },
        dismissButton = { TextButton(onClick = { reset = false }) { Text(stringResource(R.string.action_cancel)) } })
    styleKey?.let { k -> HomeCatalog.rowsByKey[k]?.let { row ->
        StyleDialog(row, draft.styles[k] ?: RowStyle(), dynamicColor, onClose = { styleKey = null }) { style ->
            draft = draft.copy(styles = if (style == RowStyle()) draft.styles - k else draft.styles + (k to style))
            styleKey = null
        }
    } }
}

@Composable
private fun OrderMenu(label: String, enabled: Boolean, index: Int, count: Int,
    up: () -> Unit, down: () -> Unit, appearance: (() -> Unit)? = null) {
    var open by remember { mutableStateOf(false) }
    Box {
        GlyphButton(R.drawable.more, stringResource(R.string.home_options, label), enabled) { open = true }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text(stringResource(R.string.home_move_up)) }, enabled = index > 0,
                onClick = { open = false; up() })
            DropdownMenuItem(text = { Text(stringResource(R.string.home_move_down)) }, enabled = index < count - 1,
                onClick = { open = false; down() })
            appearance?.let { action ->
                DropdownMenuItem(text = { Text(stringResource(R.string.appearance_title)) }, onClick = { open = false; action() })
            }
        }
    }
}
