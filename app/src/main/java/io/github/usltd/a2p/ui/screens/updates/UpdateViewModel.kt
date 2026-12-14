package io.github.usltd.a2p.ui.screens.updates

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.usltd.a2p.core.update.*
import io.github.usltd.a2p.data.update.UpdateRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

internal enum class UpdatePhase { IDLE, CHECKING, AVAILABLE, NONE, DOWNLOADING, DOWNLOADED, ERROR }

internal data class UpdateUiState(
    val channel: UpdateChannel,
    val phase: UpdatePhase = UpdatePhase.IDLE,
    val update: AvailableUpdate? = null,
    val progress: Int = 0,
    val error: String? = null,
) {
    val busy get() = phase == UpdatePhase.CHECKING || phase == UpdatePhase.DOWNLOADING
}

@HiltViewModel
internal class UpdateViewModel @Inject constructor(private val repository: UpdateRepository) : ViewModel() {
    private val mutable = MutableStateFlow(UpdateUiState(repository.channel()))
    val state = mutable.asStateFlow()
    private var operation: Job? = null
    private var downloaded: File? = null

    fun selectChannel(channel: UpdateChannel) {
        if (mutable.value.busy || channel == mutable.value.channel) return
        repository.setChannel(channel)
        clearDownload()
        mutable.value = UpdateUiState(channel)
        check()
    }

    fun check() {
        if (operation?.isActive == true) return
        clearDownload()
        val channel = mutable.value.channel
        mutable.value = UpdateUiState(channel, UpdatePhase.CHECKING)
        operation = viewModelScope.launch {
            try {
                val update = repository.check(channel)
                mutable.value = UpdateUiState(channel, if (update == null) UpdatePhase.NONE else UpdatePhase.AVAILABLE, update)
            } catch (e: CancellationException) {
                mutable.value = UpdateUiState(channel)
                throw e
            } catch (e: Exception) { fail(e) }
        }
    }

    fun download() {
        if (operation?.isActive == true) return
        val update = mutable.value.update ?: return
        clearDownload()
        mutable.update { it.copy(phase = UpdatePhase.DOWNLOADING, progress = 0, error = null) }
        operation = viewModelScope.launch {
            try {
                downloaded = repository.download(update) { percent -> mutable.update { it.copy(progress = percent) } }
                mutable.update { it.copy(phase = UpdatePhase.DOWNLOADED, progress = 100) }
            } catch (e: CancellationException) {
                mutable.update { it.copy(phase = UpdatePhase.AVAILABLE, progress = 0) }
                throw e
            } catch (e: Exception) { fail(e) }
        }
    }

    fun cancel() { operation?.cancel() }

    // Unknown-sources permission is granted by the user in Android Settings, never by root.
    fun installIntent(): Intent = if (!repository.canInstall()) repository.permissionIntent()
        else repository.installIntent(checkNotNull(downloaded))

    fun installError(e: Exception) { mutable.update { it.copy(error = e.message ?: "Installer unavailable") } }

    private fun fail(e: Exception) {
        mutable.update { it.copy(phase = UpdatePhase.ERROR, error = e.message ?: "Update failed") }
    }

    private fun clearDownload() {
        downloaded?.delete()
        downloaded = null
    }
}
