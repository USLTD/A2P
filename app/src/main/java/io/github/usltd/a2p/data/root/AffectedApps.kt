package io.github.usltd.a2p.data.root

import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.core.config.TARGET
import io.github.usltd.a2p.core.config.SYSTEM_UI_TARGET

/** Fixed commands only. SystemUI must never be force-stopped. */
internal object AffectedApps {
    val packages = listOf(TARGET)
    val shellCommands = packages.map { "am force-stop --user current $it" }
    val adbCommand = shellCommands.joinToString("\n") { "adb shell $it" }

    // Success requires replacement PIDs, not just a successful signal.
    val systemUiCommand = """
        (
          old=$(pidof $SYSTEM_UI_TARGET) || exit 1
          [ -n "${'old" ] || exit 1
          for p in __D__old; do
            case "__D__p" in *[!0-9]*|"") exit 1;; esac
          done
          kill -TERM __D__old || exit 1
          for attempt in 1 2 3 4 5 6 7 8 9 10; do
            sleep 1
            new=$(pidof $SYSTEM_UI_TARGET) || continue
            [ -n "__D__new" ] || continue
            remaining=0
            for p in __D__old; do
              case " __D__new " in *" __D__p "*) remaining=1;; esac
            done
            [ "__D__remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    // Quote the substitution for both the ADB host and the device shell.
    val systemUiAdbCommand = "adb shell \"su -c 'kill -TERM \\\$(pidof $SYSTEM_UI_TARGET)'\""
    const val rebootCommand = "adb reboot"

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> shellCommands.single()
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}}old" ] || exit 1
          for p in ${'old; do
            case "__D__p" in *[!0-9]*|"") exit 1;; esac
          done
          kill -TERM __D__old || exit 1
          for attempt in 1 2 3 4 5 6 7 8 9 10; do
            sleep 1
            new=$(pidof $SYSTEM_UI_TARGET) || continue
            [ -n "__D__new" ] || continue
            remaining=0
            for p in __D__old; do
              case " __D__new " in *" __D__p "*) remaining=1;; esac
            done
            [ "__D__remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    // Quote the substitution for both the ADB host and the device shell.
    val systemUiAdbCommand = "adb shell \"su -c 'kill -TERM \\\$(pidof $SYSTEM_UI_TARGET)'\""
    const val rebootCommand = "adb reboot"

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> shellCommands.single()
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}}old; do
            case "${'p" in *[!0-9]*|"") exit 1;; esac
          done
          kill -TERM __D__old || exit 1
          for attempt in 1 2 3 4 5 6 7 8 9 10; do
            sleep 1
            new=$(pidof $SYSTEM_UI_TARGET) || continue
            [ -n "__D__new" ] || continue
            remaining=0
            for p in __D__old; do
              case " __D__new " in *" __D__p "*) remaining=1;; esac
            done
            [ "__D__remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    // Quote the substitution for both the ADB host and the device shell.
    val systemUiAdbCommand = "adb shell \"su -c 'kill -TERM \\\$(pidof $SYSTEM_UI_TARGET)'\""
    const val rebootCommand = "adb reboot"

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> shellCommands.single()
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}}p" in *[!0-9]*|"") exit 1;; esac
          done
          kill -TERM ${'old || exit 1
          for attempt in 1 2 3 4 5 6 7 8 9 10; do
            sleep 1
            new=$(pidof $SYSTEM_UI_TARGET) || continue
            [ -n "__D__new" ] || continue
            remaining=0
            for p in __D__old; do
              case " __D__new " in *" __D__p "*) remaining=1;; esac
            done
            [ "__D__remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    // Quote the substitution for both the ADB host and the device shell.
    val systemUiAdbCommand = "adb shell \"su -c 'kill -TERM \\\$(pidof $SYSTEM_UI_TARGET)'\""
    const val rebootCommand = "adb reboot"

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> shellCommands.single()
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}}old || exit 1
          for attempt in 1 2 3 4 5 6 7 8 9 10; do
            sleep 1
            new=$(pidof $SYSTEM_UI_TARGET) || continue
            [ -n "${'new" ] || continue
            remaining=0
            for p in __D__old; do
              case " __D__new " in *" __D__p "*) remaining=1;; esac
            done
            [ "__D__remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    // Quote the substitution for both the ADB host and the device shell.
    val systemUiAdbCommand = "adb shell \"su -c 'kill -TERM \\\$(pidof $SYSTEM_UI_TARGET)'\""
    const val rebootCommand = "adb reboot"

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> shellCommands.single()
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}}new" ] || continue
            remaining=0
            for p in ${'old; do
              case " __D__new " in *" __D__p "*) remaining=1;; esac
            done
            [ "__D__remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    // Quote the substitution for both the ADB host and the device shell.
    val systemUiAdbCommand = "adb shell \"su -c 'kill -TERM \\\$(pidof $SYSTEM_UI_TARGET)'\""
    const val rebootCommand = "adb reboot"

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> shellCommands.single()
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}}old; do
              case " ${'new " in *" __D__p "*) remaining=1;; esac
            done
            [ "__D__remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    // Quote the substitution for both the ADB host and the device shell.
    val systemUiAdbCommand = "adb shell \"su -c 'kill -TERM \\\$(pidof $SYSTEM_UI_TARGET)'\""
    const val rebootCommand = "adb reboot"

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> shellCommands.single()
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}}new " in *" ${'p "*) remaining=1;; esac
            done
            [ "__D__remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    // Quote the substitution for both the ADB host and the device shell.
    val systemUiAdbCommand = "adb shell \"su -c 'kill -TERM \\\$(pidof $SYSTEM_UI_TARGET)'\""
    const val rebootCommand = "adb reboot"

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> shellCommands.single()
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}}p "*) remaining=1;; esac
            done
            [ "${'remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    // Quote the substitution for both the ADB host and the device shell.
    val systemUiAdbCommand = "adb shell \"su -c 'kill -TERM \\\$(pidof $SYSTEM_UI_TARGET)'\""
    const val rebootCommand = "adb reboot"

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> shellCommands.single()
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}}remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    // Quote the substitution for both the ADB host and the device shell.
    val systemUiAdbCommand = "adb shell \"su -c 'kill -TERM \\\$(pidof $SYSTEM_UI_TARGET)'\""
    const val rebootCommand = "adb reboot"

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> shellCommands.single()
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}
