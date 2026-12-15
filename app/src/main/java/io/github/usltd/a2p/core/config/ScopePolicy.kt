package io.github.usltd.a2p.core.config

import io.github.usltd.a2p.BuildConfig

/** Core scope is always desired. Host scope is driven only by effective features. */
internal object ScopePolicy {
    const val CORE_PACKAGE = BuildConfig.APPLICATION_ID

    val recommendedPackages: Set<String>
        get() = setOf(CORE_PACKAGE) + HookTarget.entries.map { it.packageName }

    fun missingCore(grantedPackages: Collection<String>): Set<String> =
        if (CORE_PACKAGE in grantedPackages) emptySet() else setOf(CORE_PACKAGE)

    fun missingHosts(targets: Set<HookTarget>, grantedPackages: Collection<String>): Set<String> =
        targets.mapTo(linkedSetOf()) { it.packageName } - grantedPackages.toSet()

    fun desiredPackages(config: Config): Set<String> =
        setOf(CORE_PACKAGE) + config.requiredTargets.map { it.packageName }
}
