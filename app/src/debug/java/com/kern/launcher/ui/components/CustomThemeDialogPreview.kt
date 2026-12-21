package com.kern.launcher.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Custom theme picker, OLED start", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun CustomThemeDialogOledPreview() {
    MaterialTheme {
        CustomThemeDialog(
            initialBgHex = "#000000",
            initialAccentHex = "#FFFFFF",
            initialTextHex = "#FFFFFF",
            sharpCorners = true,
            onApply = { _, _, _ -> },
            onDismiss = {}
        )
    }
}

@Preview(name = "Custom theme picker, purple custom", showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun CustomThemeDialogCustomPreview() {
    MaterialTheme {
        CustomThemeDialog(
            initialBgHex = "#11001C",
            initialAccentHex = "#BD93F9",
            initialTextHex = "#F8F8F2",
            sharpCorners = true,
            onApply = { _, _, _ -> },
            onDismiss = {}
        )
    }
}
