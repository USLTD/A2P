package io.github.usltd.a2p.hooks.core

import android.util.Log

internal fun log(msg: String) { Log.i("A2P", msg) }
internal inline fun safe(name: String, body: () -> Unit): Boolean = try { body(); true } catch (e: Throwable) {
    Log.w("A2P", "$name skipped", e); false
}
