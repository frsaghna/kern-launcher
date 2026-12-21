package com.kern.launcher.ui.theme

import android.app.Activity
import android.view.WindowManager
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.kern.launcher.model.UserSettings

data class PaletteColors(
    val bg: Color,
    val accent: Color,
    val text: Color
)

val DEFAULT_PALETTE = PaletteColors(Color(0xFF000000), Color(0xFFFFFFFF), Color(0xFFFFFFFF))

fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        val cleanHex = hex.trim().removePrefix("#")
        val colorInt = when (cleanHex.length) {
            6 -> android.graphics.Color.parseColor("#$cleanHex")
            8 -> android.graphics.Color.parseColor("#$cleanHex")
            else -> return fallback
        }
        Color(colorInt)
    } catch (e: Exception) {
        fallback
    }
}

@Composable
fun getThemeColorScheme(palette: String, userSettings: UserSettings = UserSettings()): ColorScheme {
    // v5: exactly two themes. Deleted preset names fall back to OLED black.
    val (bg, accent, text) = if (ThemeSelection.resolve(palette) == ThemeSelection.CUSTOM) {
        Triple(
            parseHexColor(userSettings.customBgColor, Color(0xFF000000)),
            parseHexColor(userSettings.customAccentColor, Color(0xFFFFFFFF)),
            parseHexColor(userSettings.customTextColor, Color(0xFFFFFFFF))
        )
    } else {
        Triple(DEFAULT_PALETTE.bg, DEFAULT_PALETTE.accent, DEFAULT_PALETTE.text)
    }

    val onVariantText = text.copy(alpha = 0.7f)
    val surfaceColor = if (bg == Color(0xFF000000)) Color(0xFF121212) else bg.copy(alpha = 0.9f)

    return darkColorScheme(
        primary = accent,
        onPrimary = bg,
        primaryContainer = accent.copy(alpha = 0.2f),
        onPrimaryContainer = accent,
        secondary = accent,
        onSecondary = bg,
        secondaryContainer = accent.copy(alpha = 0.15f),
        onSecondaryContainer = accent,
        tertiary = accent,
        onTertiary = bg,
        background = bg,
        onBackground = text,
        surface = surfaceColor,
        onSurface = text,
        surfaceVariant = surfaceColor,
        onSurfaceVariant = onVariantText,
        outline = accent.copy(alpha = 0.4f),
        outlineVariant = accent.copy(alpha = 0.2f),
        scrim = Color.Black
    )
}

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF00FF66),
    onPrimary = Color(0xFF000000),
    secondary = Color(0xFF00FF66),
    onSecondary = Color(0xFF000000),
    background = Color(0xFFF8F9FA),
    onBackground = Color(0xFF212529),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF212529),
    surfaceVariant = Color(0xFFE9ECEF),
    onSurfaceVariant = Color(0xFF495057),
    outline = Color(0xFFCED4DA)
)

@Composable
fun KernTheme(
    userSettings: UserSettings = UserSettings(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (!userSettings.isDarkMode) {
        LightColorScheme
    } else {
        getThemeColorScheme(userSettings.themePalette, userSettings)
    }

    val typography = createKernTypography(userSettings.fontStyle)
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            if (userSettings.isTransparentBg) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
                window.setBackgroundDrawableResource(android.R.color.transparent)
                window.decorView.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WALLPAPER)
                window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(colorScheme.background.toArgb()))
                window.decorView.setBackgroundColor(colorScheme.background.toArgb())
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
            }
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !userSettings.isDarkMode
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
