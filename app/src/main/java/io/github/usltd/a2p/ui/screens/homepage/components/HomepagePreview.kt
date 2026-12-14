package io.github.usltd.a2p.ui.screens.homepage.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.ui.components.*

/** A layout preview, not a live Settings screenshot. Optional host rows may be absent. */
@Composable
internal fun HomepagePreview(layout: HomeLayout, accountFirst: Boolean, personalize: Boolean, full: Boolean) {
    val groups = HomepageLayoutPolicy.groups(layout, accountFirst)
    val visible = if (full) groups else groups.take(2)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        visible.forEach { key ->
            val group = HomeCatalog.groupsByKey.getValue(key)
            if (key == HomepageLayoutPolicy.ACCOUNT_GROUP) {
                PreferenceGroup(1) {
                    PreferenceRow(stringResource(R.string.home_google_account), icon = R.drawable.person)
                }
            } else {
                val rows = HomepageLayoutPolicy.rows(layout, group, personalize)
                PreferenceGroup(rows.size) { i ->
                    val row = HomeCatalog.rowsByKey.getValue(rows[i])
                    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RowIcon(row, layout.styles[row.key] ?: RowStyle())
                        Text(row.label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        Text(stringResource(R.string.home_preview_note), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
