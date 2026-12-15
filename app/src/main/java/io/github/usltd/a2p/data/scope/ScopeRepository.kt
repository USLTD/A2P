package io.github.usltd.a2p.data.scope

import androidx.annotation.MainThread
import com.highcapable.yukihookapi.YukiHook
import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.core.config.ScopePolicy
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
        return ScopeSnapshot(HookTarget.fromPackages(packages), ScopePolicy.missingCore(packages).isEmpty())
    }

    /** Separate request: modern frameworks may decline or omit self scope. */
    @MainThread
    fun requestCore(result: (Boolean, String?) -> Unit) =
        requestMissing({ ScopePolicy.missingCore(it) }, result)

    @MainThread
    fun request(targets: Set<HookTarget>, result: (Boolean, String?) -> Unit) =
        requestMissing({ ScopePolicy.missingHosts(targets, it) }, result)

    private fun requestMissing(missingPackages: (Collection<String>) -> Set<String>, result: (Boolean, String?) -> Unit) {
        val scope = YukiHook.Module.scope
        check(scope.isAvailable) { "Scope service unavailable" }
        val missing = missingPackages(scope.packages)
        if (missing.isEmpty()) {
            result(true, null)
            return
        }
        scope.request(*missing.toTypedArray()) { approved, error, _ -> result(approved, error) }
    }
}
