package io.github.usltd.a2p.hooks.systemui.quicksettings

import android.app.Fragment
import android.content.Context
import android.os.Bundle
import android.view.View
import com.highcapable.yukihookapi.hook.core.YukiHookCreator
import com.highcapable.yukihookapi.hook.param.PackageParam
import io.github.usltd.a2p.hooks.core.log
import io.github.usltd.a2p.hooks.core.reflection.HostClasses
import io.github.usltd.a2p.hooks.core.safe
import java.lang.reflect.Field
import java.lang.reflect.Modifier

/** Restore the native fragment and Axion's combined-shade policy as one feature. */
@Suppress("DEPRECATION") // The host itself uses android.app.Fragment.
internal class QuickSettingsHooks(private val host: PackageParam, loader: ClassLoader) {
    private val classes = HostClasses(loader)
    @Volatile private var nativeSelected = false

    fun install() = safe("native QS and shade setup") {
        val axion = classes.resolve("com.android.systemui.qs.ax.fragment.AxQsFragmentCompose")
        val native = classes.resolve("com.android.systemui.qs.composefragment.QSFragmentCompose")
        val qs = classes.resolve("com.android.systemui.plugins.qs.QS")
        check(Fragment::class.java.isAssignableFrom(axion) && Fragment::class.java.isAssignableFrom(native))
        check(qs.isAssignableFrom(axion) && qs.isAssignableFrom(native))
        val manager = classes.resolve("com.android.systemui.fragments.FragmentHostManager")
        val extension = classes.resolve("com.android.systemui.fragments.FragmentHostManager\$ExtensionFragmentManager")
        val service = classes.resolve("com.android.systemui.fragments.FragmentService")
        val provider = classes.resolve("javax.inject.Provider")
        val outer = field(extension, "this\$0", manager)
        val serviceField = field(manager, "mManager", service)
        val injectionMap = service.getDeclaredField("mInjectionMap").apply { isAccessible = true }
        check(Map::class.java.isAssignableFrom(injectionMap.type))
        val instantiate = extension.getDeclaredMethod("instantiate", Context::class.java, String::class.java, Bundle::class.java)
        val inject = extension.getDeclaredMethod("instantiateWithInjections", Context::class.java, String::class.java, Bundle::class.java).apply { isAccessible = true }
        check(instantiate.returnType == Fragment::class.java && inject.returnType == Fragment::class.java)

        val policy = classes.resolve("com.android.systemui.qs.ax.domain.AxQsShadePolicy")
        val separate = policy.getDeclaredMethod("isSeparateShade")
        check(separate.returnType == Boolean::class.javaPrimitiveType)
        val visibility = classes.resolve("com.android.systemui.qs.ax.ui.panels.AxNotificationStackVisibility")
        val quickHidden = field(visibility, "quickQsHidden", Boolean::class.javaPrimitiveType!!)
        val collapsing = field(visibility, "separateShadeCollapsing", Boolean::class.javaPrimitiveType!!)
        field(visibility, "requestedVisibility", Int::class.javaObjectType)
        val applyVisibility = visibility.getDeclaredMethod("apply", View::class.java)
        check(applyVisibility.returnType == Void.TYPE)

        val handles = mutableListOf<YukiHookCreator.ChainMemberHooker.Handle>()
        try {
            with(host) {
                handles.add(separate.intercept {
                    if (nativeSelected) false else proceed()
                })
                handles.add(applyVisibility.intercept {
                    if (nativeSelected) safe("combined shade visibility") {
                        instanceOrNull?.let {
                            quickHidden.setBoolean(it, false)
                            collapsing.setBoolean(it, false)
                        }
                    }
                    // Preserve requestedVisibility; never force notifications visible.
                    proceed()
                })
                handles.add(instantiate.intercept {
                    if (args.getOrNull(1) == native.name) {
                        // FragmentManager can restore a previously selected native fragment.
                        val original = proceed()
                        if (native.isInstance(original)) nativeSelected = true
                        original
                    } else if (args.getOrNull(1) != axion.name) {
                        proceed()
                    } else {
                        val replacement = try {
                            val owner = checkNotNull(instanceOrNull)
                            val fragmentService = serviceField.get(outer.get(owner))
                            val providers = injectionMap.get(fragmentService) as Map<*, *>
                            // Both native and Axion startables must have registered.
                            check(provider.isInstance(providers[native.name]) && provider.isInstance(providers[axion.name]))
                            val candidate = inject.invoke(owner, args[0], native.name, args[2])
                            candidate?.takeIf(native::isInstance)
                        } catch (e: Exception) {
                            log("Native QS unavailable: ${e.javaClass.simpleName}")
                            null
                        } catch (e: LinkageError) {
                            log("Native QS incompatible: ${e.javaClass.simpleName}")
                            null
                        }
                        nativeSelected = replacement != null
                        replacement ?: proceed()
                    }
                })
            }
        } catch (t: Throwable) {
            nativeSelected = false
            handles.asReversed().forEach { runCatching { it.remove() } }
            throw t
        }
        log("Native QS and shade hooks registered")
    }

    private fun field(owner: Class<*>, name: String, type: Class<*>): Field =
        owner.getDeclaredField(name).apply {
            check(this.type == type && !Modifier.isStatic(modifiers))
            isAccessible = true
        }
}
