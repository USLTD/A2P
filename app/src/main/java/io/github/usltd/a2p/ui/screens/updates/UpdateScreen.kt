package io.github.usltd.a2p.ui.screens.updates

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.usltd.a2p.BuildConfig
import io.github.usltd.a2p.R
import io.github.usltd.a2p.core.update.UpdateChannel
import io.github.usltd.a2p.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UpdateScreen(viewModel: UpdateViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(Unit) { if (state.phase == UpdatePhase.IDLE) viewModel.check() }
    Page(stringResource(R.string.updates_title), onBack) {
        ToneCard {
            CategoryIcon(if (state.phase == UpdatePhase.NONE) R.drawable.check else R.drawable.download)
            Text(stringResource(when (state.phase) {
                UpdatePhase.IDLE -> R.string.updates_title
                UpdatePhase.CHECKING -> R.string.updates_checking
                UpdatePhase.AVAILABLE -> R.string.updates_available
                UpdatePhase.NONE -> R.string.updates_none
                UpdatePhase.DOWNLOADING -> R.string.updates_downloading
                UpdatePhase.DOWNLOADED -> R.string.updates_downloaded
                UpdatePhase.ERROR -> R.string.updates_failed
            }), style = MaterialTheme.typography.headlineMedium)
            state.update?.let { Text("${it.manifest.versionName} (${it.manifest.versionCode})") }
            if (state.phase == UpdatePhase.DOWNLOADING) {
                LinearProgressIndicator(progress = { state.progress / 100f }, modifier = Modifier.fillMaxWidth())
                Text(stringResource(R.string.updates_percent, state.progress))
            }
            when (state.phase) {
                UpdatePhase.CHECKING, UpdatePhase.DOWNLOADING ->
                    OutlinedButton(onClick = viewModel::cancel) { Text(stringResource(R.string.updates_cancel)) }
                UpdatePhase.AVAILABLE ->
                    Button(onClick = viewModel::download) { Text(stringResource(R.string.updates_download)) }
                UpdatePhase.DOWNLOADED -> {
                    Button(onClick = {
                        try { context.startActivity(viewModel.installIntent()) }
                        catch (e: Exception) { viewModel.installError(e) }
                    }) { Text(stringResource(R.string.updates_install)) }
                    Text(stringResource(R.string.updates_install_help), style = MaterialTheme.typography.bodySmall)
                }
                else -> Button(onClick = viewModel::check) { Text(stringResource(R.string.updates_check)) }
            }
        }
        state.error?.let { Issue(it) }
        SectionHeader(stringResource(R.string.updates_channel))
        ToneCard {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                UpdateChannel.entries.forEachIndexed { index, channel ->
                    SegmentedButton(
                        selected = state.channel == channel,
                        enabled = !state.busy,
                        onClick = { viewModel.selectChannel(channel) },
                        shape = SegmentedButtonDefaults.itemShape(index, UpdateChannel.entries.size)
                    ) { Text(stringResource(if (channel == UpdateChannel.STABLE) R.string.updates_stable else R.string.updates_development)) }
                }
            }
        }
        state.update?.notes?.takeIf { it.isNotBlank() }?.let {
            SectionHeader(stringResource(R.string.updates_notes))
            ToneCard { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
        PreferenceGroup(1) {
            PreferenceRow(stringResource(R.string.updates_installed), "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        }
    }
}
