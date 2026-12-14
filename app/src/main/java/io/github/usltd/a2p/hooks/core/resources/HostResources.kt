package io.github.usltd.a2p.hooks.core.resources

import android.annotation.SuppressLint
import android.content.res.AssetManager
import android.content.res.Resources
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.usltd.a2p.core.config.HookTarget
import java.util.WeakHashMap

/**
 * Resource IDs are specific to the host's resource table, not A2P's R class.
 * Cache only IDs, never themed drawables or resolved colors. Do not retain activity Resources.
 */
internal class HostResources(private val target: HookTarget) {
    private enum class Kind(val type: String) {
        DRAWABLE("drawable"), STRING("string"), COLOR("color"), DIMENSION("dimen")
    }
    private data class Key(val kind: Kind, val name: String)
    private class Table(val assets: AssetManager) {
        val ids = HashMap<Key, Int>()
    }
    private val tables = WeakHashMap<Resources, Table>()

    @DrawableRes
    fun drawable(resources: Resources, name: String): Int = resolve(resources, Kind.DRAWABLE, name)

    @StringRes
    fun string(resources: Resources, name: String): Int = resolve(resources, Kind.STRING, name)

    @ColorRes
    fun color(resources: Resources, name: String): Int = resolve(resources, Kind.COLOR, name)

    @DimenRes
    fun dimension(resources: Resources, name: String): Int = resolve(resources, Kind.DIMENSION, name)

    // Host resource names cannot be linked against A2P's compiled R identifiers.
    @SuppressLint("DiscouragedApi")
    private fun resolve(resources: Resources, kind: Kind, name: String): Int = synchronized(tables) {
        val assets = resources.assets
        val table = tables[resources]?.takeIf { it.assets === assets }
            ?: Table(assets).also { tables[resources] = it }
        val key = Key(kind, name)
        table.ids[key]?.let { return@synchronized it }
        resources.getIdentifier(name, kind.type, target.packageName).also { id ->
            // Retry absent resources after a later resource/overlay change.
            if (id != 0) table.ids[key] = id
        }
    }
}
