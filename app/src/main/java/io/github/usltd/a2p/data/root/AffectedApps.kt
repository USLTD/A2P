package io.github.usltd.a2p.data.root

import io.github.usltd.a2p.core.config.TARGET

/** Keep this allowlist in sync with the static Xposed scope. Never accept arbitrary package names. */
internal object AffectedApps {
    val packages = listOf(TARGET)
    val shellCommands = packages.map { "am force-stop --user current $it" }
    val adbCommand = shellCommands.joinToString("\n") { "adb shell $it" }
}
