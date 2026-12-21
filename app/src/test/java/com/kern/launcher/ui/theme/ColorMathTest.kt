package com.kern.launcher.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorMathTest {

    @Test
    fun hexValidationAndNormalization() {
        assertTrue(ColorMath.isValidHex("#00FF66"))
        assertTrue(ColorMath.isValidHex("00ff66"))
        assertFalse(ColorMath.isValidHex("#00FF6"))
        assertFalse(ColorMath.isValidHex("#GGGGGG"))
        assertEquals("#00FF66", ColorMath.normalizeHex("00ff66"))
        assertEquals("#00FF66", ColorMath.normalizeHex("#FF00FF66"))
        assertNull(ColorMath.normalizeHex("not-a-color"))
    }

    @Test
    fun hsvRoundTrip() {
        listOf("#000000", "#FFFFFF", "#FF0000", "#00FF66", "#58A6FF", "#BD93F9", "#123456").forEach { hex ->
            val hsv = ColorMath.hexToHsv(hex)
            assertEquals(hex, ColorMath.hsvToHex(hsv.hue, hsv.saturation, hsv.value))
        }
    }

    @Test
    fun hsvKnownValues() {
        val red = ColorMath.hexToHsv("#FF0000")
        assertEquals(0f, red.hue, 0.01f)
        assertEquals(1f, red.saturation, 0.01f)
        assertEquals(1f, red.value, 0.01f)
        assertEquals("#00FF00", ColorMath.hsvToHex(120f, 1f, 1f))
        assertEquals("#000000", ColorMath.hsvToHex(200f, 0.5f, 0f))
    }

    @Test
    fun contrastRatio() {
        assertEquals(21.0, ColorMath.contrastRatio("#000000", "#FFFFFF"), 0.01)
        assertEquals(1.0, ColorMath.contrastRatio("#123456", "#123456"), 0.01)
        assertTrue(ColorMath.contrastRatio("#FFFFFF", "#000000") > ColorMath.contrastRatio("#777777", "#000000"))
        assertTrue(ColorMath.prefersBlackText("#FFFFFF"))
        assertFalse(ColorMath.prefersBlackText("#000000"))
    }

    @Test
    fun themeSelectionFallback() {
        assertEquals(ThemeSelection.CUSTOM, ThemeSelection.resolve("CUSTOM"))
        assertEquals(ThemeSelection.CUSTOM, ThemeSelection.resolve("custom"))
        assertEquals(ThemeSelection.OLED_BLACK, ThemeSelection.resolve("OLEDBLACK"))
        // Deleted v1 presets fall back to OLED black, never crash.
        assertEquals(ThemeSelection.OLED_BLACK, ThemeSelection.resolve("DRACULA"))
        assertEquals(ThemeSelection.OLED_BLACK, ThemeSelection.resolve("SERIKA_DARK"))
        assertEquals(ThemeSelection.OLED_BLACK, ThemeSelection.resolve(null))
        assertEquals(ThemeSelection.OLED_BLACK, ThemeSelection.resolve(""))
    }
}
