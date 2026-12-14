package io.github.usltd.a2p.core.config

/** Stable wire names are preserved for home_layout_v1 and schema-1 backups. */
internal enum class HomepageGlyph(val resourceName: String, val label: String) {
    ORIGINAL("", "Original"),
    NETWORK("ic_homepage_network", "Network"),
    DEVICES("ic_homepage_connected_device", "Devices"),
    APPS("ic_homepage_apps", "Apps"),
    NOTIFICATIONS("ic_homepage_notification", "Notifications"),
    SOUND("ic_homepage_sound", "Sound"),
    DISPLAY("ic_homepage_display", "Display"),
    WALLPAPER("ic_homepage_wallpaper", "Wallpaper"),
    BATTERY("ic_homepage_battery", "Battery"),
    STORAGE("ic_homepage_storage", "Storage"),
    SYSTEM("ic_homepage_system_dashboard", "System"),
    INFO("ic_homepage_about", "Info"),
    SECURITY("ic_homepage_security", "Security"),
    LOCATION("ic_homepage_location", "Location"),
    ACCESSIBILITY("ic_homepage_accessibility", "Accessibility");

    companion object {
        private val byName = entries.associateBy { it.resourceName }
        fun fromResourceName(name: String): HomepageGlyph? = byName[name]
    }
}
