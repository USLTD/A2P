package io.github.usltd.a2p.data.root

import io.github.usltd.a2p.core.config.HookTarget
import io.github.usltd.a2p.core.config.TARGET
import io.github.usltd.a2p.core.config.SYSTEM_UI_TARGET

/** Fixed commands only. SystemUI must never be force-stopped. */
internal object AffectedApps {
    private const val settingsCommand = "am force-stop --user current $TARGET"

    // Success requires replacement PIDs, not just a successful signal.
    val systemUiCommand = """
        (
          old=$(pidof $SYSTEM_UI_TARGET) || exit 1
          [ -n "${'$'}old" ] || exit 1
          for p in ${'$'}old; do
            case "${'$'}p" in *[!0-9]*|"") exit 1;; esac
          done
          kill -TERM ${'$'}old || exit 1
          for attempt in 1 2 3 4 5 6 7 8 9 10; do
            sleep 1
            new=$(pidof $SYSTEM_UI_TARGET) || continue
            [ -n "${'$'}new" ] || continue
            remaining=0
            for p in ${'$'}old; do
              case " ${'$'}new " in *" ${'$'}p "*) remaining=1;; esac
            done
            [ "${'$'}remaining" -eq 0 ] && exit 0
          done
          exit 1
        )
    """.trimIndent()

    fun command(target: HookTarget): String = when (target) {
        HookTarget.SETTINGS -> settingsCommand
        HookTarget.SYSTEM_UI -> systemUiCommand
    }
}
