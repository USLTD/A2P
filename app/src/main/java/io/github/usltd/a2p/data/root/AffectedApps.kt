package io.github.usltd.a2p.data.root

import io.github.usltd.a2p.core.config.TARGET

/** Only ordinary apps may use force-stop. Persistent SystemUI requires a reboot in this version. */
internal object AffectedApps {
    val packages = listOf(TARGET)
    val shellCommands = packages.map { "am force-stop --user current $it" }
    val adbCommand = shellCommands.joinToString("\n") { "adb shell $it" }
}
