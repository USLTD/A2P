package io.github.usltd.a2p

import io.github.usltd.a2p.hooks.core.reflection.HostClasses
import org.junit.Assert.assertSame
import org.junit.Test

class ResourcePolicyTest {
    @Test fun hostClassResolverUsesProvidedLoader() {
        val loader = javaClass.classLoader!!
        val resolver = HostClasses(loader)
        val name = javaClass.name
        assertSame(javaClass, resolver.resolve(name))
        assertSame(resolver.resolve(name), resolver.resolve(name))
    }
}
