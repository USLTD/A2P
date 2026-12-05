package io.github.usltd.a2p.ui.screens.dashboard

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.highcapable.yukihookapi.YukiHook
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.usltd.a2p.core.config.Config
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.core.config.HomeLayout
import io.github.usltd.a2p.core.config.TARGET
import io.github.usltd.a2p.data.backup.BackupCodec
import io.github.usltd.a2p.data.preferences.AppPreferences
import io.github.usltd.a2p.data.preferences.AppearanceSettings
import io.github.usltd.a2p.data.preferences.PreferencesRepository
import io.github.usltd.a2p.data.root.RestartRepository
import io.github.usltd.a2p.data.root.RestartResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
internal class DashboardViewModel @Inject constructor(
    private val repository: PreferencesRepository,
    private val appPreferences: AppPreferences,
    private val restartRepository: RestartRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    private val mutableState = MutableStateFlow(DashboardUiState(changed = appPreferences.pending()))
    val state = mutableState.asStateFlow()
    val appearance = appPreferences.appearance
    private val lock = Mutex()
    fun updateAppearance(value: AppearanceSettings) = appPreferences.updateAppearance(value)

    fun onServiceChanged(available: Boolean) {
        mutableState.update { it.copy(service = available, ready = false) }
        refresh()
    }
    fun refresh() = viewModelScope.launch {
        lock.withLock {
            mutableState.update { it.copy(ready = false, scope = false, preferencesAvailable = false, apiVersion = null, problem = "", framework = "Waiting for Xposed service") }
            if (!state.value.service) return@withLock
            try {
                val executor = YukiHook.Status.Executor
                val framework = "${executor.name} ${executor.version}"
                val moduleScope = YukiHook.Module.scope
                val scope = moduleScope.isAvailable && TARGET in moduleScope.packages
                mutableState.update { it.copy(framework = framework, scope = scope, apiVersion = executor.apiVersion) }
                check(executor.apiVersion >= 101) { "libxposed API 101 or later required" }
                val config = withContext(Dispatchers.IO) { Config.read(repository.open()) }
                mutableState.update { it.copy(config = config, preferencesAvailable = it.service, ready = it.service && scope) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { showError(e) }
        }
    }
    fun requestScope() {
        try {
            val moduleScope = YukiHook.Module.scope
            check(moduleScope.isAvailable) { "Scope service unavailable" }
            moduleScope.request(TARGET) { approved, errorMessage, _ ->
                if (approved) refresh() else mutableState.update { it.copy(problem = errorMessage ?: "Scope not approved") }
            }
        } catch (e: Exception) { showError(e) }
    }
    private fun saved(config: Config) {
        appPreferences.setPending(true)
        mutableState.update { it.copy(config = config, changed = true, problem = "", message = "Saved", restartResult = null) }
    }
    fun saveFlags(updates: Map<Feature, Boolean>, resetLayout: Boolean = false) = viewModelScope.launch {
        lock.withLock {
            try {
                check(state.value.ready) { "Settings scope or preferences unavailable" }
                val config = withContext(Dispatchers.IO) { repository.saveFlags(repository.open(), updates, resetLayout) }
                saved(config)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { showError(e) }
        }
    }
    suspend fun saveLayout(layout: HomeLayout) = lock.withLock {
        check(state.value.ready && state.value.config[Feature.ENABLED] && state.value.config[Feature.HOME]) { "Native homepage or preferences unavailable" }
        val config = withContext(Dispatchers.IO) {
            val p = repository.open()
            repository.saveLayout(p, layout)
            Config.read(p)
        }
        saved(config)
    }
    fun resetHomepage() = saveFlags(listOf(Feature.HOME, Feature.ACCOUNT, Feature.PERSONALIZE, Feature.ICONS).associateWith { it.default }, true)
    fun resetAll() = saveFlags(Feature.entries.associateWith { it.default }, true)
    fun resetLayout() = saveFlags(emptyMap(), true)

    fun restartAffected() {
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true, restartResult = null, message = "") }
        viewModelScope.launch {
            try {
                lock.withLock {
                    val result = restartRepository.forceStopAffected()
                    if (result == RestartResult.Stopped) appPreferences.setPending(false)
                    mutableState.update { it.copy(restartResult = result, changed = if (result == RestartResult.Stopped) false else it.changed) }
                }
            } finally { mutableState.update { it.copy(busy = false) } }
        }
    }
    fun dismissRestartResult() { mutableState.update { it.copy(restartResult = null) } }
    fun confirmManualRestart() = viewModelScope.launch {
        lock.withLock {
            appPreferences.setPending(false)
            mutableState.update { it.copy(changed = false, restartResult = null, message = "Restart confirmed") }
        }
    }
    fun exportConfiguration(uri: Uri) = backupOperation {
        val config = Config.read(repository.open())
        val output = context.contentResolver.openOutputStream(uri, "wt") ?: error("Cannot open destination")
        output.use { it.write(BackupCodec.encode(config).toByteArray(Charsets.UTF_8)) }
        null
    }
    fun importConfiguration(uri: Uri) = backupOperation {
        val input = context.contentResolver.openInputStream(uri) ?: error("Cannot open file")
        val bytes = input.use { stream ->
            val buffer = ByteArray(4096)
            val output = java.io.ByteArrayOutputStream()
            while (true) {
                val count = stream.read(buffer)
                if (count < 0) break
                require(output.size() + count <= BackupCodec.MAX_BYTES) { "Configuration file is too large" }
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        }
        repository.replace(repository.open(), BackupCodec.decode(bytes.toString(Charsets.UTF_8)))
    }
    private fun backupOperation(operation: () -> Config?) {
        if (state.value.busy) return
        mutableState.update { it.copy(busy = true, problem = "") }
        viewModelScope.launch {
            try {
                lock.withLock {
                    check(state.value.ready) { "Settings scope or preferences unavailable" }
                    val config = withContext(Dispatchers.IO) { operation() }
                    if (config != null) saved(config) else mutableState.update { it.copy(message = "Exported", problem = "") }
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { showError(e) }
            finally { mutableState.update { it.copy(busy = false) } }
        }
    }
    fun clearMessage() { mutableState.update { it.copy(message = "") } }
    private fun showError(e: Exception) { mutableState.update { it.copy(problem = e.message ?: "Unable to access configuration") } }
}
