package io.github.usltd.a2p.ui.screens.dashboard

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.highcapable.yukihookapi.YukiHook
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.usltd.a2p.BuildConfig
import io.github.usltd.a2p.core.config.RestartPlan
import io.github.usltd.a2p.core.config.Config
import io.github.usltd.a2p.core.config.Feature
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.data.scope.ScopeRepository
import io.github.usltd.a2p.data.backup.BackupCodec
import io.github.usltd.a2p.data.preferences.AppPreferences
import io.github.usltd.a2p.data.preferences.AppearanceSettings
import io.github.usltd.a2p.data.preferences.PreferencesRepository
import io.github.usltd.a2p.data.root.RestartRepository
import io.github.usltd.a2p.data.root.RestartResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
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
    private val scopeRepository: ScopeRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    private val mutableState = MutableStateFlow(DashboardUiState(pendingTargets = appPreferences.pendingTargets()))
    val state = mutableState.asStateFlow()
    val appearance = appPreferences.appearance
    private val lock = Mutex()
    // One automatic attempt per ViewModel lifetime. Never loop on a refusal.
    private var coreScopeAttempted = false
    private var scopeRequestGeneration = 0
    fun updateAppearance(value: AppearanceSettings) = appPreferences.updateAppearance(value)

    fun onServiceChanged(available: Boolean) {
        if (!available) scopeRequestGeneration++
        mutableState.update { it.copy(service = available, ready = false,
            requestingScope = available && it.requestingScope,
            requestingCoreScope = available && it.requestingCoreScope) }
        refresh()
    }
    fun refresh() = viewModelScope.launch {
        lock.withLock {
            mutableState.update { it.copy(ready = false, moduleActive = null, selfScopeGranted = null, grantedScopes = emptySet(), scopeAvailable = false, preferencesAvailable = false, apiVersion = null, pendingTargets = appPreferences.pendingTargets(), problem = "", framework = "Waiting for Xposed service") }
            if (!state.value.service) return@withLock
            try {
                val executor = YukiHook.Status.Executor
                val framework = "${executor.name} ${executor.version}"
                val active = YukiHook.Status.isModuleActive
                val scopes = scopeRepository.granted()
                val granted = scopes?.targets
                mutableState.update { it.copy(framework = framework, moduleActive = active, selfScopeGranted = scopes?.selfGranted, grantedScopes = granted.orEmpty(), scopeAvailable = scopes != null, apiVersion = executor.apiVersion) }
                check(executor.apiVersion >= 101) { "libxposed API 101 or later required" }
                val config = withContext(Dispatchers.IO) { Config.read(repository.open()) }
                if (!state.value.service) return@withLock
                if (granted != null) {
                    val plan = observeRestarts(config, granted)
                    appPreferences.setKnownScopes(granted)
                    mutableState.update { it.copy(pendingTargets = plan.pendingTargets) }
                }
                mutableState.update { it.copy(config = config, preferencesAvailable = it.service, ready = it.service && active) }
                if (!coreScopeAttempted && state.value.coreScopeMissing && !state.value.scopeRequestInProgress && !state.value.busy) {
                    requestCoreScope(automatic = true)
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { showError(e) }
        }
    }
    fun requestCoreScope(automatic: Boolean = false) {
        val current = state.value
        if (!current.coreScopeMissing || current.scopeRequestInProgress || current.busy) return
        coreScopeAttempted = true
        val generation = ++scopeRequestGeneration
        mutableState.update { it.copy(requestingCoreScope = true) }
        try {
            scopeRepository.requestCore { approved, error ->
                if (generation == scopeRequestGeneration) {
                    mutableState.update { it.copy(requestingCoreScope = false) }
                    if (!approved && !automatic) mutableState.update {
                        it.copy(message = error ?: context.getString(io.github.usltd.a2p.R.string.core_scope_not_granted))
                    }
                    refresh()
                }
            }
            // Some frameworks never answer a self-scope request. Do not let
            // that prevent an explicit request for a real host.
            viewModelScope.launch {
                delay(30_000)
                if (generation == scopeRequestGeneration && state.value.requestingCoreScope) {
                    scopeRequestGeneration++
                    mutableState.update { it.copy(requestingCoreScope = false) }
                    refresh()
                }
            }
        } catch (e: Exception) {
            mutableState.update { it.copy(requestingCoreScope = false) }
            if (!automatic) showError(e)
        }
    }

    fun requestScope() {
        val current = state.value
        if (!current.ready || !current.scopeAvailable || current.scopeRequestInProgress || current.busy || current.missingScopes.isEmpty()) return
        val generation = ++scopeRequestGeneration
        mutableState.update { it.copy(requestingScope = true, problem = "") }
        try {
            scopeRepository.request(current.config.requiredTargets) { approved, error ->
                if (generation == scopeRequestGeneration) {
                    mutableState.update { it.copy(requestingScope = false) }
                    if (!approved) mutableState.update { it.copy(message = error ?: "Scope not granted") }
                    refresh()
                }
            }
        } catch (e: Exception) {
            mutableState.update { it.copy(requestingScope = false) }
            showError(e)
        }
    }

    private fun observeRestarts(config: Config, grants: Set<HookTarget>): RestartPlan {
        val plan = RestartPlan.observe(
            appPreferences.restartPlan(), config, grants,
            BuildConfig.VERSION_CODE, appPreferences.bootCount(), appPreferences.pendingTargets()
        )
        appPreferences.saveRestartPlan(plan)
        appPreferences.completeRestorationMigration()
        return plan
    }

    private fun saved(config: Config) {
        val current = state.value
        val grants = if (current.scopeAvailable) current.grantedScopes else appPreferences.knownScopes()
        val pending = if (grants != null) observeRestarts(config, grants).pendingTargets
            else current.pendingTargets
        mutableState.update { it.copy(config = config, pendingTargets = pending, problem = "", message = "Saved", restartResult = null) }
    }
    fun saveFlags(updates: Map<Feature, Boolean>) = viewModelScope.launch {
        lock.withLock {
            try {
                check(state.value.ready) { "Configuration unavailable" }
                val config = withContext(Dispatchers.IO) { repository.saveFlags(repository.open(), updates) }
                saved(config)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { showError(e) }
        }
    }
    fun resetAll() = saveFlags(Feature.entries.associateWith { it.default })

    fun restartAffected(target: HookTarget) {
        if (state.value.busy || target !in state.value.pendingTargets) return
        mutableState.update { it.copy(busy = true, restartResult = null, restartTarget = target, message = "") }
        viewModelScope.launch {
            try {
                lock.withLock {
                    val current = state.value
                    if (target !in current.pendingTargets) return@withLock
                    // Refresh desired snapshot before stopping the process.
                    val scopes = if (current.service) scopeRepository.granted() else null
                    val before = if (current.preferencesAvailable && scopes != null) {
                        val latest = withContext(Dispatchers.IO) { Config.read(repository.open()) }
                        val plan = observeRestarts(latest, scopes.targets)
                        appPreferences.setKnownScopes(scopes.targets)
                        mutableState.update { it.copy(config = latest, grantedScopes = scopes.targets,
                            scopeAvailable = true, selfScopeGranted = scopes.selfGranted, pendingTargets = plan.pendingTargets) }
                        plan
                    } else null
                    if (before != null && target !in before.pendingTargets) return@withLock
                    val result = restartRepository.apply(target)
                    val success = result == RestartResult.Stopped || result == RestartResult.Restarted
                    val pending = if (success && before != null && state.value.service && state.value.scopeAvailable) {
                        val confirmed = before.restarted(target)
                        appPreferences.saveRestartPlan(confirmed)
                        // A write or grant change outside this app during restart may
                        // require another restart. Retain the known restart boundary.
                        val observed = runCatching { scopeRepository.granted() }.getOrNull()
                        if (observed != null) {
                            val latest = try {
                                withContext(Dispatchers.IO) { Config.read(repository.open()) }
                            } catch (e: CancellationException) { throw e }
                            catch (e: Exception) { null }
                            if (latest != null) {
                                appPreferences.setKnownScopes(observed.targets)
                                val plan = observeRestarts(latest, observed.targets)
                                mutableState.update { it.copy(config = latest, grantedScopes = observed.targets, selfScopeGranted = observed.selfGranted) }
                                plan.pendingTargets
                            } else confirmed.pendingTargets
                        } else confirmed.pendingTargets
                    } else state.value.pendingTargets
                    mutableState.update { it.copy(restartResult = result, pendingTargets = pending, rootUnavailable = result == RestartResult.NoRoot) }
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { showError(e) }
            finally { mutableState.update { it.copy(busy = false) } }
        }
    }
    fun dismissRestartResult() { mutableState.update { it.copy(restartResult = null, restartTarget = null) } }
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
                    check(state.value.ready) { "Configuration unavailable" }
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
