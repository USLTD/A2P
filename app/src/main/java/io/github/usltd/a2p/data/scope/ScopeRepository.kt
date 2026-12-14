package io.github.usltd.a2p.data.scope

import androidx.annotation.MainThread
import com.highcapable.yukihookapi.YukiHook
import io.github.usltd.a2p.BuildConfig
import io.github.usltd.a2p.core.config.HookTarget
import javax.inject.Inject
import javax.inject.Singleton

internal data class ScopeSnapshot(
    val targets: Set<HookTarget>,
    val selfGranted: Boolean,
)

@Singleton
internal class ScopeRepository @Inject constructor() {
    @MainThread
    fun granted(): ScopeSnapshot? {
        val scope = YukiHook.Module.scope
        if (!scope.isAvailable) return null
        val packages = scope.packages
        return ScopeSnapshot(HookTarget.fromPackages(packages), BuildConfig.APPLICATION_ID in packages)
    }

    @MainThread
    fun request(targets: Set<HookTarget>, result: (Boolean, String?) -> Unit) {
        val scope = YukiHook.Module.scope
        check(scope.isAvailable) { "Scope service unavailable" }
        val missing = targets - HookTarget.fromPackages(scope.packages)
        if (missing.isEmpty()) {
            result(true, null)
            return
        }
        scope.request(*missing.map { it.packageName }.toTypedArray()) { approved, error, _ ->
            result(approved, error)
        }
    }
}
