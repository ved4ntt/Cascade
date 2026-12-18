package com.supershade.ui.settings

/**
 * The pages the settings are split into. The home screen lists them, and [SettingsScreen] shows only the
 * sections of the page it is given ([ALL] shows everything, as the old single long screen did).
 */
enum class SettingsPage {
    ALL,
    SYSTEM,
    GESTURES,
    APPEARANCE,
    TILES,
    NOTIFICATIONS,
    ABOUT;

    /** Whether the section that belongs to [other] is shown on this page. */
    fun shows(other: SettingsPage): Boolean = this == ALL || this == other

    val title: String
        get() = when (this) {
            ALL -> "All settings"
            SYSTEM -> "Permissions & integration"
            GESTURES -> "Gestures & controls"
            APPEARANCE -> "Appearance"
            TILES -> "Quick tiles & grid"
            NOTIFICATIONS -> "Notifications"
            ABOUT -> "About & updates"
        }
}
