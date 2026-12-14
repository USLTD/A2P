package io.github.usltd.a2p.core.config

// Stable keys read from begonia's top_level_settings_expressive.xml. Optional
// entries may be hidden by their own controllers; never create them here.
internal data class HomeRow(val key: String, val label: String)
internal data class HomeGroup(val key: String, val label: String, val rows: List<HomeRow>)
internal object HomeCatalog {
    private fun row(key: String, label: String) = HomeRow("top_level_$key", label)
    val groups = listOf(
        HomeGroup("top_level_account_category", "Google account group", emptyList()),
        HomeGroup("top_level_connectivity_category", "Connectivity", listOf(row("network", "Network and internet"), row("connected_devices", "Connected devices"))),
        HomeGroup("top_level_personalize_category", "Apps and appearance", listOf(row("apps", "Apps"), row("notifications", "Notifications"), row("sound", "Sound and vibration"), row("priority_modes", "Modes"), row("communal", "Hub mode"), row("display", "Display"), HomeRow("personalize", "Personalize"), row("wallpaper", "Wallpaper and style"))),
        HomeGroup("top_level_system_info_category", "Device", listOf(row("storage", "Storage"), row("battery", "Battery"), row("system", "System"), row("about_device", "About phone"))),
        HomeGroup("top_level_security_privacy_category", "Security and accounts", listOf(row("safety_center", "Security and privacy"), row("security", "Security"), row("privacy", "Privacy"), row("location", "Location"), row("accounts", "Accounts"), row("supervision", "Parental controls"), row("emergency", "Safety and emergency"))),
        HomeGroup("top_level_support_category", "Accessibility and support", listOf(row("accessibility", "Accessibility"), row("support", "Support")))
    )
    val groupsByKey = groups.associateBy { it.key }
    val rowsByKey = groups.flatMap { it.rows }.associateBy { it.key }
    val rowKeys = rowsByKey.keys
    val glyphs = HomepageGlyph.entries.associate { it.resourceName to it.label }
    private val groupKeys = groupsByKey.keys.toList()
    fun defaultGroups(accountFirst: Boolean): List<String> = groupKeys.let { keys -> if (accountFirst) keys else keys.drop(1).toMutableList().apply { add(size - 1, keys.first()) } }
}
