package io.github.usltd.a2p.ui.screens.dashboard

import io.github.usltd.a2p.core.config.Config

internal data class DashboardUiState(
    val service: Boolean = false,
    val scope: Boolean = false,
    val framework: String = "Waiting for Xposed service",
    val problem: String = "",
    val changed: Boolean = false,
    val ready: Boolean = false,
    val config: Config = Config(emptyMap()),
)
