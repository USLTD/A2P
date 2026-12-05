package io.github.usltd.a2p.ui.screens.homepage

internal fun moved(list: List<String>, from: Int, to: Int): List<String> =
    if (from !in list.indices || to !in list.indices || from == to) list else list.toMutableList().apply { add(to, removeAt(from)) }
