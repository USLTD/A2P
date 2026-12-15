package io.github.usltd.a2p.core.config

import kotlinx.serialization.Serializable

/** Last restart boundary, not a host acknowledgement. Uses stable wire keys. */
@Serializable
internal data class RestartPlan(
    val baseline: Map<String, Set<String>>,
    val desired: Map<String, Set<String>>,
    val forced: Set<String>,
    val versionCode: Int,
    val bootCount: Int?,
) {
    val pendingTargets: Set<HookTarget>
        get() = HookTarget.entries.filterTo(linkedSetOf()) { target ->
            target.packageName in forced || baseline[target.packageName] != desired[target.packageName]
        }

    fun valid(): Boolean {
        val targets = HookTarget.entries.map { it.packageName }.toSet()
        return baseline.keys == targets && desired.keys == targets && forced.all { it in targets } &&
            versionCode > 0 && (bootCount == null || bootCount >= 0)
    }

    fun afterBoot(currentBoot: Int?): RestartPlan =
        if (bootCount != null && currentBoot != null && currentBoot > bootCount)
            copy(baseline = desired, forced = emptySet(), bootCount = currentBoot)
        else this

    fun restarted(target: HookTarget): RestartPlan {
        val key = target.packageName
        return copy(baseline = baseline + (key to desired.getValue(key)), forced = forced - key)
    }

    companion object {
        fun observe(
            previous: RestartPlan?, config: Config, grants: Set<HookTarget>,
            versionCode: Int, bootCount: Int?, legacyPending: Set<HookTarget> = emptySet(),
        ): RestartPlan {
            val desired = HookTarget.entries.associate { target ->
                target.packageName to if (target in grants) config.activeFeatures(target).mapTo(linkedSetOf()) { it.key } else emptySet()
            }
            if (previous == null || !previous.valid()) {
                return RestartPlan(desired, desired,
                    legacyPending.map { it.packageName }.toSet() + desired.filterValues { it.isNotEmpty() }.keys,
                    versionCode, bootCount)
            }
            val plan = previous.afterBoot(bootCount)
            val boundaryUnknown = plan.versionCode != versionCode ||
                (plan.bootCount != null && bootCount != null && bootCount < plan.bootCount)
            val forced = if (boundaryUnknown) plan.forced + desired.keys.filter {
                plan.baseline.getValue(it).isNotEmpty() || plan.desired.getValue(it).isNotEmpty() || desired.getValue(it).isNotEmpty()
            } else plan.forced
            // Do not infer a future reboot from an unavailable boot count.
            return plan.copy(desired = desired, forced = forced, versionCode = versionCode, bootCount = bootCount)
        }
    }
}
