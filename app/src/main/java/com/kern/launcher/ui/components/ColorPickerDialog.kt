package com.kern.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kern.launcher.ui.theme.ColorMath
import com.kern.launcher.ui.theme.parseHexColor

/**
 * Custom theme editor, redesigned for v5.
 *
 * Design brief: Kaf and friends setting a CUSTOM theme; one job, pick
 * bg/accent/text and see exactly how Kern will look before applying.
 * Raw, terminal, harmonious. Retro-terminal Swiss: OLED black surface,
 * hairline borders, sharp corners, monospace type, small-caps labels.
 * Signature element: the live mini-Kern preview at the top, rendered in
 * the candidate colors. Gradients appear only inside the saturation/value
 * plane and hue rail, where they are the data.
 */

private enum class ColorTarget(val label: String) {
    BG("BG"),
    ACCENT("ACCENT"),
    TEXT("TEXT")
}

@Composable
fun CustomThemeDialog(
    initialBgHex: String,
    initialAccentHex: String,
    initialTextHex: String,
    sharpCorners: Boolean,
    onApply: (bgHex: String, accentHex: String, textHex: String) -> Unit,
    onDismiss: () -> Unit
) {
    var bgHex by remember { mutableStateOf(ColorMath.normalizeHex(initialBgHex) ?: "#000000") }
    var accentHex by remember { mutableStateOf(ColorMath.normalizeHex(initialAccentHex) ?: "#FFFFFF") }
    var textHex by remember { mutableStateOf(ColorMath.normalizeHex(initialTextHex) ?: "#FFFFFF") }
    var target by remember { mutableStateOf(ColorTarget.ACCENT) }

    val corner = if (sharpCorners) 0.dp else 12.dp
    val hairline = Color.White.copy(alpha = 0.22f)

    fun hexFor(t: ColorTarget): String = when (t) {
        ColorTarget.BG -> bgHex
        ColorTarget.ACCENT -> accentHex
        ColorTarget.TEXT -> textHex
    }

    fun setHex(t: ColorTarget, hex: String) {
        when (t) {
            ColorTarget.BG -> bgHex = hex
            ColorTarget.ACCENT -> accentHex = hex
            ColorTarget.TEXT -> textHex = hex
        }
    }

    val currentHex = hexFor(target)
    val currentHsv = ColorMath.hexToHsv(currentHex)
    val contrast = ColorMath.contrastRatio(textHex, bgHex)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(corner))
                .border(1.dp, hairline, RoundedCornerShape(corner)),
            color = Color.Black
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "CUSTOM THEME",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 3.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(14.dp))

                MiniKernPreview(bgHex = bgHex, accentHex = accentHex, textHex = textHex, corner = corner)

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColorTarget.entries.forEach { entry ->
                        val selected = entry == target
                        val swatch = parseHexColor(hexFor(entry), Color.Black)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(corner))
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) parseHexColor(accentHex, Color.White) else hairline,
                                    shape = RoundedCornerShape(corner)
                                )
                                .clickable { target = entry }
                                .semantics { contentDescription = "Edit ${entry.label} color, currently ${hexFor(entry)}" }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(swatch)
                                        .border(1.dp, hairline)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = entry.label,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp,
                                    letterSpacing = 2.sp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SaturationValuePlane(
                    hue = currentHsv.hue,
                    saturation = currentHsv.saturation,
                    value = currentHsv.value,
                    corner = corner,
                    onChange = { saturation, value ->
                        setHex(target, ColorMath.hsvToHex(currentHsv.hue, saturation, value))
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                HueRail(
                    hue = currentHsv.hue,
                    corner = corner,
                    onChange = { hue ->
                        setHex(target, ColorMath.hsvToHex(hue, currentHsv.saturation, currentHsv.value))
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                HexField(
                    hex = currentHex,
                    corner = corner,
                    onValidHex = { setHex(target, it) }
                )

                if (contrast < 4.5) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "contrast ${String.format("%.1f", contrast)}:1 — text on this background may be hard to read",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.55f)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(corner),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            "CANCEL",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = Color.White
                        )
                    }
                    val accentColor = parseHexColor(accentHex, Color.White)
                    Button(
                        onClick = {
                            onApply(bgHex, accentHex, textHex)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(corner),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            "APPLY",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            color = if (ColorMath.prefersBlackText(accentHex)) Color.Black else Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniKernPreview(bgHex: String, accentHex: String, textHex: String, corner: Dp) {
    val bg = parseHexColor(bgHex, Color.Black)
    val accent = parseHexColor(accentHex, Color.White)
    val text = parseHexColor(textHex, Color.White)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(corner))
            .background(bg)
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(corner))
            .semantics { contentDescription = "Preview of Kern in the candidate colors" }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Column {
            Text(
                text = "21:47",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = text
            )
            Text(
                text = "MON 21 DEC",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                color = text.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accent, RoundedCornerShape(corner))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "> whats",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = text
                )
                Spacer(modifier = Modifier.width(2.dp))
                Box(
                    modifier = Modifier
                        .width(8.dp)
                        .height(15.dp)
                        .background(accent)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(16.dp)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "WhatsApp",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = accent
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "  Spotify",
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                color = text.copy(alpha = 0.75f)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "  Termux",
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                color = text.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun SaturationValuePlane(
    hue: Float,
    saturation: Float,
    value: Float,
    corner: Dp,
    onChange: (saturation: Float, value: Float) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(corner))
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(corner))
            .semantics { contentDescription = "Saturation and brightness plane. Drag to pick, or type a hex value below." }
            .pointerInput(hue) {
                detectTapGestures { offset ->
                    onChange(
                        (offset.x / size.width).coerceIn(0f, 1f),
                        1f - (offset.y / size.height).coerceIn(0f, 1f)
                    )
                }
            }
            .pointerInput(hue) {
                detectDragGestures { change, _ ->
                    change.consume()
                    onChange(
                        (change.position.x / size.width).coerceIn(0f, 1f),
                        1f - (change.position.y / size.height).coerceIn(0f, 1f)
                    )
                }
            }
    ) {
        val pureHue = parseHexColor(ColorMath.hsvToHex(hue, 1f, 1f), Color.Red)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(Color.White, pureHue)))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
        )
        val handleSize = 28.dp
        Box(
            modifier = Modifier
                .offset(
                    x = (maxWidth * saturation) - handleSize / 2,
                    y = (maxHeight * (1f - value)) - handleSize / 2
                )
                .size(handleSize)
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape)
                .padding(2.dp)
                .border(1.5.dp, Color.Black, CircleShape)
        )
    }
}

@Composable
private fun HueRail(
    hue: Float,
    corner: Dp,
    onChange: (hue: Float) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .semantics { contentDescription = "Hue rail. Drag to change hue, or type a hex value below." }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onChange((offset.x / size.width).coerceIn(0f, 1f) * 360f)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    onChange((change.position.x / size.width).coerceIn(0f, 1f) * 360f)
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(corner))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(corner))
        )
        Box(
            modifier = Modifier
                .offset(x = (maxWidth * (hue / 360f)) - 2.dp)
                .width(4.dp)
                .height(26.dp)
                .background(Color.White)
                .border(1.dp, Color.Black)
        )
    }
}

@Composable
private fun HexField(
    hex: String,
    corner: Dp,
    onValidHex: (String) -> Unit
) {
    var text by remember(hex) { mutableStateOf(hex) }
    val valid = ColorMath.isValidHex(text)
    Column {
        OutlinedTextField(
            value = text,
            onValueChange = { input ->
                text = input
                ColorMath.normalizeHex(input)?.let(onValidHex)
            },
            singleLine = true,
            textStyle = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = Color.White
            ),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            isError = !valid,
            shape = RoundedCornerShape(corner),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.White,
                unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                errorBorderColor = Color(0xFFFF5555),
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Hex color value" }
        )
        if (!valid) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "enter a hex value like #00FF66",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = Color(0xFFFF5555)
            )
        }
    }
}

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
