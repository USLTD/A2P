package io.github.usltd.a2p.data.scope

import androidx.annotation.MainThread
import com.highcapable.yukihookapi.YukiHook
import io.github.usltd.a2p.core.config.HookTarget
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ScopeRepository @Inject constructor() {
    @MainThread
    fun granted(): Set<HookTarget>? {
        val scope = YukiHook.Module.scope
        return if (scope.isAvailable) HookTarget.fromPackages(scope.packages) else null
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
