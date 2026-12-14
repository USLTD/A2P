package io.github.usltd.a2p.hooks.core.reflection

import java.util.concurrent.ConcurrentHashMap

/** One instance per injected host class loader. Never resolve host classes using the module loader. */
internal class HostClasses(private val loader: ClassLoader) {
    private val classes = ConcurrentHashMap<String, Class<*>>()

    fun resolve(name: String): Class<*> =
        classes.computeIfAbsent(name) { Class.forName(it, false, loader) }
}
