package io.github.usltd.a2p.hooks.systemui.power

import com.highcapable.yukihookapi.hook.param.PackageParam
import io.github.usltd.a2p.hooks.core.log
import io.github.usltd.a2p.hooks.core.reflection.HostClasses
import io.github.usltd.a2p.hooks.core.safe
import java.lang.reflect.Modifier

/** Select the existing ordinary restart action instead of Axion's advanced submenu. */
internal class PowerMenuHooks(private val host: PackageParam, loader: ClassLoader) {
    private val classes = HostClasses(loader)

    fun install() = safe("standard restart menu") {
        // Restrict this hook to the inspected Axion implementation.
        classes.resolve("com.android.systemui.axion.volume.AxionVolumeDialogPlugin")
        val dialog = classes.resolve("com.android.systemui.globalactions.GlobalActionsDialogLite")
        val restart = classes.resolve("com.android.systemui.globalactions.GlobalActionsDialogLite\$RestartAction")
        val lineage = dialog.getDeclaredField("mLineageGlobalActions")
        check(lineage.type.name == "lineageos.app.LineageGlobalActions")
        check(!Modifier.isStatic(lineage.modifiers))
        check(restart.getDeclaredConstructor(dialog).declaringClass == restart)
        check(restart.getDeclaredMethod("onPress").returnType == Void.TYPE)
        check(restart.getDeclaredMethod("onLongPress").returnType == Boolean::class.javaPrimitiveType)

        val submenu = dialog.getDeclaredMethod("shouldShowRestartSubmenu")
        check(submenu.returnType == Boolean::class.javaPrimitiveType && !Modifier.isStatic(submenu.modifiers))
        with(host) {
            submenu.intercept { false }
        }
        // The host still handles restart execution, safe mode, user restrictions,
        // lockscreen authentication and emergency actions. Never hook those methods.
        log("Standard restart menu hook registered")
    }
}
