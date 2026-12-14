package io.github.usltd.a2p.core.config

internal enum class HookTarget(val packageName: String, val label: String) {
    SETTINGS(TARGET, "Settings"),
    SYSTEM_UI(SYSTEM_UI_TARGET, "System UI");

    companion object {
        fun fromPackages(packages: Collection<String>): Set<HookTarget> =
            entries.filterTo(linkedSetOf()) { it.packageName in packages }
    }
}
