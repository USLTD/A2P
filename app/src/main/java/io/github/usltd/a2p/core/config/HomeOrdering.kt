package io.github.usltd.a2p.core.config

internal fun List<String>.shift(key: String, delta: Int): List<String> = toMutableList().apply {
    val i = indexOf(key); val j = i + delta
    if (i in indices && j in indices) { removeAt(i); add(j, key) }
}
internal fun completeOrder(custom: List<String>, defaults: List<String>) = (custom + defaults).distinct().filter { it in defaults }

