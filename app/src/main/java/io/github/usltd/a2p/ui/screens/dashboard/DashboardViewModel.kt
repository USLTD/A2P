package io.github.usltd.a2p.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.highcapable.yukihookapi.YukiHook
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.usltd.a2p.core.config.*
import io.github.usltd.a2p.data.preferences.PreferencesRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@HiltViewModel
internal class DashboardViewModel @Inject constructor(
    private val repository: PreferencesRepository,
) : ViewModel() {
    private val mutableState = MutableStateFlow(DashboardUiState())
    val state = mutableState.asStateFlow()
    private val lock = Mutex()

    fun onServiceChanged(available: Boolean) {
        mutableState.update { it.copy(service = available, ready = false) }
        refresh()
    }

    fun refresh() = viewModelScope.launch {
        lock.withLock {
            mutableState.update { it.copy(ready = false, scope = false, problem = "", framework = "Waiting for Xposed service") }
            if (!state.value.service) return@withLock
            try {
                val executor = YukiHook.Status.Executor
                val framework = "${executor.name} ${executor.version} · API ${executor.apiVersion}"
                val moduleScope = YukiHook.Module.scope
                val scope = moduleScope.isAvailable && TARGET in moduleScope.packages
                mutableState.update { it.copy(framework = framework, scope = scope) }
                check(executor.apiVersion >= 101) { "libxposed API 101 or later required" }
                val config = withContext(Dispatchers.IO) { Config.read(repository.open()) }
                mutableState.update { it.copy(config = config, ready = it.service && scope) }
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

    fun saveFlags(updates: Map<Feature, Boolean>, resetLayout: Boolean) {
        viewModelScope.launch {
            lock.withLock {
                try {
                    check(state.value.ready) { "Settings scope or preferences unavailable" }
                    val config = withContext(Dispatchers.IO) { repository.saveFlags(repository.open(), updates, resetLayout) }
                    mutableState.update { it.copy(config = config, changed = true, problem = "") }
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { showError(e) }
            }
        }
    }

    suspend fun saveLayout(layout: HomeLayout) = lock.withLock {
        check(state.value.ready && state.value.config[Feature.ENABLED] && state.value.config[Feature.HOME]) { "Native homepage or preferences unavailable" }
        val config = withContext(Dispatchers.IO) {
            val p = repository.open()
            repository.saveLayout(p, layout)
            Config.read(p)
        }
        mutableState.update { it.copy(config = config, changed = true, problem = "") }
    }

    private fun showError(e: Exception) {
        mutableState.update { it.copy(problem = e.message ?: "Unable to access configuration") }
    }
}
