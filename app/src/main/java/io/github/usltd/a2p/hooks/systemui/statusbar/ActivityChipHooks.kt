package io.github.usltd.a2p.hooks.systemui.statusbar

import com.highcapable.yukihookapi.hook.param.PackageParam
import io.github.usltd.a2p.hooks.core.log
import io.github.usltd.a2p.hooks.core.reflection.HostClasses
import io.github.usltd.a2p.hooks.core.safe
import java.lang.reflect.Modifier

/** Select Axion's existing native-chip branch without changing stored settings. */
internal class ActivityChipHooks(private val host: PackageParam, loader: ClassLoader) {
    private val classes = HostClasses(loader)

    fun install() = safe("native activity chips") {
        val settings = classes.resolve("com.android.systemui.axdynamicbar.domain.AxDynamicBarSettings")
        val refiner = classes.resolve("com.android.systemui.axdynamicbar.domain.AxDynamicBarChipsRefiner")
        val secure = classes.resolve("com.android.systemui.util.settings.SecureSettings")
        val implementation = classes.resolve("com.android.systemui.util.settings.SecureSettingsImpl")
        val proxy = classes.resolve("com.android.systemui.util.settings.UserSettingsProxy")
        val flow = classes.resolve("kotlinx.coroutines.flow.ReadonlyStateFlow")
        val model = classes.resolve("com.android.systemui.statusbar.chips.ui.model.MultipleOngoingActivityChipsModel")
        val native = classes.resolve("com.android.systemui.statusbar.chips.ui.compose.OngoingActivityChipsKt")
        classes.resolve("com.android.systemui.statusbar.pipeline.shared.ui.composable.StatusBarRootKt")
        classes.resolve("com.android.systemui.axdynamicbar.ui.compose.AxDynamicBarChipKt")
        check(secure.isAssignableFrom(implementation) && proxy.isAssignableFrom(implementation))
        val gate = settings.getDeclaredField("isEnabled")
        check(gate.type == flow && !Modifier.isStatic(gate.modifiers))
        check(settings.getDeclaredField("secureSettings").type == secure)
        check(refiner.getDeclaredField("settings").type == settings)
        val refresh = settings.getDeclaredMethod("refresh")
        check(refresh.returnType == Void.TYPE && !Modifier.isStatic(refresh.modifiers))
        val readInt = proxy.getDeclaredMethod("getIntForUser", Int::class.javaPrimitiveType!!, String::class.java, Int::class.javaPrimitiveType!!)
        check(readInt.returnType == Int::class.javaPrimitiveType && !Modifier.isAbstract(readInt.modifiers))
        check(native.declaredMethods.any {
            it.name == "OngoingActivityChips" && Modifier.isStatic(it.modifiers) &&
                it.returnType == Void.TYPE && it.parameterTypes.firstOrNull() == model
        })
        val read = implementation.getDeclaredMethod("getStringForUser", Int::class.javaPrimitiveType!!, String::class.java)
        check(read.returnType == String::class.java && !Modifier.isStatic(read.modifiers))
        with(host) {
            read.intercept {
                if (isDynamicBarGate(args.getOrNull(1))) "0" else proceed()
            }
        }
        log("Native activity chip gate registered")
    }

    companion object {
        internal fun isDynamicBarGate(key: Any?): Boolean = key == "ax_dynamic_bar_enabled"
    }
}
