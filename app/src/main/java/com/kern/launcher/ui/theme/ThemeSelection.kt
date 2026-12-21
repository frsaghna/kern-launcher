package com.kern.launcher.ui.theme

/**
 * Kern v5 has exactly two themes: OLED black and custom.
 * Any stored preset name from older versions falls back to OLED black.
 */
object ThemeSelection {
    const val OLED_BLACK = "OLEDBLACK"
    const val CUSTOM = "CUSTOM"

    fun resolve(storedPalette: String?): String =
        if (storedPalette?.trim()?.uppercase() == CUSTOM) CUSTOM else OLED_BLACK
}
