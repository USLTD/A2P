package io.github.usltd.a2p.hooks.systemui.volume

import com.highcapable.yukihookapi.hook.param.PackageParam
import io.github.usltd.a2p.hooks.core.log
import io.github.usltd.a2p.hooks.core.safe
import java.lang.reflect.Modifier

/** Experimental provider replacement. Keep the original selection on validation failure. */
internal class VolumeDialogHooks(private val host: PackageParam, private val loader: ClassLoader) {
    fun install() = safe("native volume setup") {
        fun cls(name: String) = Class.forName(name, false, loader)
        val component = cls("com.android.systemui.dagger.DaggerReferenceGlobalRootComponent\$ReferenceSysUIComponentImpl")
        val dialog = cls("com.android.systemui.plugins.VolumeDialog")
        val axion = cls("com.android.systemui.axion.volume.AxionVolumeDialogPlugin")
        val native = cls("com.android.systemui.volume.dialog.VolumeDialogPlugin")
        check(dialog.isAssignableFrom(axion) && dialog.isAssignableFrom(native))
        val method = component.getDeclaredMethod("volumeDialog")
        val originalProvider = component.getDeclaredField("axionVolumeDialogPluginProvider")
        val provider = component.getDeclaredField("volumeDialogPluginProvider").apply { isAccessible = true }
        check(method.returnType == dialog && !Modifier.isStatic(method.modifiers))
        check(provider.type == originalProvider.type && !Modifier.isStatic(provider.modifiers))
        val get = provider.type.getMethod("get")
        with(host) {
            method.intercept {
                val owner = instanceOrNull
                val replacement = if (owner == null) null else try {
                    val candidate = get.invoke(provider.get(owner))
                    candidate?.takeIf(native::isInstance)
                } catch (e: Exception) {
                    log("Native volume unavailable: ${e.javaClass.simpleName}")
                    null
                } catch (e: LinkageError) {
                    log("Native volume incompatible: ${e.javaClass.simpleName}")
                    null
                }
                replacement ?: proceed()
            }
        }
        log("Native volume hook registered")
    }
}
