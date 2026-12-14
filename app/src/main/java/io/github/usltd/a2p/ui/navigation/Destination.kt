package io.github.usltd.a2p.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable internal data object Dashboard : NavKey
@Serializable internal data object Diagnostics : NavKey
@Serializable internal data object Backup : NavKey
@Serializable internal data object Preferences : NavKey
@Serializable internal data object Updates : NavKey

// Decode back stacks saved by older versions; no customization UI remains.
@Serializable internal data object Homepage : NavKey
@Serializable internal data object HomepageEditor : NavKey
@Serializable internal data object AboutPhone : NavKey
@Serializable internal data object Display : NavKey
@Serializable internal data object SystemUi : NavKey
