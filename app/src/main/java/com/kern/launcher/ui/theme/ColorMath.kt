package com.kern.launcher.ui.theme

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** Pure color helpers for the custom theme picker. No Android dependencies. */
object ColorMath {

    data class Hsv(val hue: Float, val saturation: Float, val value: Float)

    fun isValidHex(hex: String): Boolean {
        val clean = hex.trim().removePrefix("#")
        return (clean.length == 6 || clean.length == 8) && clean.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
    }

    /** Normalizes to #RRGGBB uppercase, or null if invalid. Alpha is dropped. */
    fun normalizeHex(hex: String): String? {
        if (!isValidHex(hex)) return null
        var clean = hex.trim().removePrefix("#").uppercase()
        if (clean.length == 8) clean = clean.substring(2)
        return "#$clean"
    }

    fun hexToRgb(hex: String): Triple<Int, Int, Int>? {
        val normalized = normalizeHex(hex) ?: return null
        val value = normalized.substring(1).toInt(16)
        return Triple((value shr 16) and 0xFF, (value shr 8) and 0xFF, value and 0xFF)
    }

    fun hexToHsv(hex: String): Hsv {
        val (r8, g8, b8) = hexToRgb(hex) ?: return Hsv(0f, 0f, 0f)
        val r = r8 / 255f
        val g = g8 / 255f
        val b = b8 / 255f
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC
        var hue = when {
            delta == 0f -> 0f
            maxC == r -> 60f * (((g - b) / delta) % 6f)
            maxC == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }
        if (hue < 0f) hue += 360f
        val saturation = if (maxC == 0f) 0f else delta / maxC
        return Hsv(hue, saturation, maxC)
    }

    fun hsvToHex(hue: Float, saturation: Float, value: Float): String {
        val h = ((hue % 360f) + 360f) % 360f
        val s = saturation.coerceIn(0f, 1f)
        val v = value.coerceIn(0f, 1f)
        val c = v * s
        val x = c * (1f - kotlin.math.abs((h / 60f) % 2f - 1f))
        val m = v - c
        val (r, g, b) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        fun channel(component: Float): Int = kotlin.math.round((component + m) * 255f).toInt().coerceIn(0, 255)
        return String.format(java.util.Locale.US, "#%02X%02X%02X", channel(r), channel(g), channel(b))
    }

    private fun relativeLuminance(hex: String): Double {
        val (r8, g8, b8) = hexToRgb(hex) ?: return 0.0
        fun linear(channel: Int): Double {
            val srgb = channel / 255.0
            return if (srgb <= 0.03928) srgb / 12.92 else ((srgb + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(r8) + 0.7152 * linear(g8) + 0.0722 * linear(b8)
    }

    /** WCAG contrast ratio between two hex colors, 1.0 to 21.0. */
    fun contrastRatio(firstHex: String, secondHex: String): Double {
        val first = relativeLuminance(firstHex)
        val second = relativeLuminance(secondHex)
        val lighter = max(first, second)
        val darker = min(first, second)
        return (lighter + 0.05) / (darker + 0.05)
    }

    /** True when black text reads better on this color than white text. */
    fun prefersBlackText(hex: String): Boolean =
        contrastRatio(hex, "#000000") >= contrastRatio(hex, "#FFFFFF")
}
