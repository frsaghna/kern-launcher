package com.kern.launcher.model

data class UserSettings(
    val isDarkMode: Boolean = true,
    val themePalette: String = "OLEDBLACK", // OLEDBLACK or CUSTOM (v5); deleted presets fall back to OLEDBLACK
    val customBgColor: String = "#0D1117",
    val customAccentColor: String = "#58A6FF",
    val customTextColor: String = "#C9D1D9",
    val sharpCorners: Boolean = true,
    val fontStyle: String = "MONOSPACE", // MONOSPACE, SANS_SERIF, SERIF, CURSIVE, MONO_BOLD, DEFAULT
    val showAppIcons: Boolean = true,
    val autoLaunchSingleMatch: Boolean = true,
    val showClock: Boolean = true,
    val clockFormat24h: Boolean = true,
    val showDate: Boolean = true,
    val autoFocusKeyboard: Boolean = true,
    val swipeLeftPackage: String = "",
    val swipeRightPackage: String = "",
    val aiProvider: String = "CHATGPT", // CHATGPT, GEMINI, PERPLEXITY, CLAUDE
    val clockAlignment: String = "LEFT", // LEFT, CENTER, RIGHT
    val appListAlignment: String = "LEFT", // LEFT, CENTER, RIGHT
    val clockFontSize: String = "MEDIUM", // SMALL, MEDIUM, LARGE
    val appListFontSize: String = "MEDIUM", // SMALL, MEDIUM, LARGE
    val isTransparentBg: Boolean = false,
    val showAppListOutlines: Boolean = true
)
