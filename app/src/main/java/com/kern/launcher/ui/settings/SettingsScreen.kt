package com.kern.launcher.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AlignHorizontalLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kern.launcher.ui.components.AppPickerDialog
import com.kern.launcher.ui.components.CustomThemeDialog
import com.kern.launcher.ui.components.HelpDialog
import com.kern.launcher.ui.theme.KernDarkSurfaceBorder
import com.kern.launcher.ui.theme.KernRed
import com.kern.launcher.ui.theme.KernTextSecondary
import com.kern.launcher.ui.theme.ThemeSelection
import com.kern.launcher.ui.theme.parseHexColor

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userSettings by viewModel.userSettings.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val context = LocalContext.current

    var showHelpDialog by remember { mutableStateOf(false) }
    var showCustomThemeDialog by remember { mutableStateOf(false) }

    // State for AppPickerDialog for Gestures
    var pickingGestureSide by remember { mutableStateOf<String?>(null) } // "LEFT" or "RIGHT"

    val cardCorner = if (userSettings.sharpCorners) 0.dp else 12.dp

    if (showHelpDialog) {
        HelpDialog(
            sharpCorners = userSettings.sharpCorners,
            onDismiss = { showHelpDialog = false }
        )
    }

    if (showCustomThemeDialog) {
        CustomThemeDialog(
            initialBgHex = userSettings.customBgColor,
            initialAccentHex = userSettings.customAccentColor,
            initialTextHex = userSettings.customTextColor,
            sharpCorners = userSettings.sharpCorners,
            onApply = { bg, accent, text -> viewModel.setCustomColors(bg, accent, text) },
            onDismiss = { showCustomThemeDialog = false }
        )
    }

    if (pickingGestureSide != null) {
        val isLeft = pickingGestureSide == "LEFT"
        AppPickerDialog(
            title = if (isLeft) "Select Swipe Left Shortcut App" else "Select Swipe Right Shortcut App",
            apps = installedApps,
            sharpCorners = userSettings.sharpCorners,
            onAppSelected = { pkg ->
                if (isLeft) viewModel.setSwipeLeftPackage(pkg)
                else viewModel.setSwipeRightPackage(pkg)
            },
            onClear = {
                if (isLeft) viewModel.setSwipeLeftPackage("")
                else viewModel.setSwipeRightPackage("")
            },
            onDismiss = { pickingGestureSide = null }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "KERN SETTINGS",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "Manual",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // General Launcher Preferences Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cardCorner)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Launcher & System Defaults",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Set Kern as Default Home Launcher",
                        subtitle = "Open Android Settings to set Kern as default launcher",
                        checked = false,
                        showSwitch = false,
                        onClick = {
                            val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    )

                    SettingToggleRow(
                        title = "Auto-launch Single Search Match",
                        subtitle = "Open application immediately when search leaves only 1 result",
                        checked = userSettings.autoLaunchSingleMatch,
                        onCheckedChange = { viewModel.toggleAutoLaunchSingleMatch(it) }
                    )

                    SettingToggleRow(
                        title = "Auto-Focus Search Keyboard",
                        subtitle = "Open soft keyboard immediately when returning to Home screen",
                        checked = userSettings.autoFocusKeyboard,
                        onCheckedChange = { viewModel.toggleAutoFocusKeyboard(it) }
                    )

                    SettingToggleRow(
                        title = "Show App Icons in Search List",
                        subtitle = "Display app launcher icons next to search result text",
                        checked = userSettings.showAppIcons,
                        onCheckedChange = { viewModel.toggleShowAppIcons(it) }
                    )

                    SettingToggleRow(
                        title = "Show List & Component Outlines",
                        subtitle = "Render borders around search items & command input box",
                        checked = userSettings.showAppListOutlines,
                        onCheckedChange = { viewModel.toggleShowAppListOutlines(it) }
                    )

                    SettingToggleRow(
                        title = "Wallpaper Passthrough (Transparent BG)",
                        subtitle = "Make launcher background semi-transparent to view your system wallpaper",
                        checked = userSettings.isTransparentBg,
                        onCheckedChange = { viewModel.toggleTransparentBg(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // AI Search Provider Preference Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cardCorner)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Command Provider ('ai <prompt>')",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Choose which AI assistant app/service is launched when using the 'ai' command:",
                        style = MaterialTheme.typography.labelSmall.copy(color = KernTextSecondary, fontSize = 12.sp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val aiProviders = listOf(
                        "CHATGPT" to "ChatGPT (OpenAI)",
                        "GEMINI" to "Google Gemini",
                        "PERPLEXITY" to "Perplexity AI",
                        "CLAUDE" to "Claude (Anthropic)"
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        aiProviders.forEach { (code, label) ->
                            val isSelected = userSettings.aiProvider.equals(code, ignoreCase = true)
                            val chipBg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            val chipTextColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(if (userSettings.sharpCorners) 0.dp else 8.dp))
                                    .background(chipBg)
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else KernDarkSurfaceBorder, RoundedCornerShape(if (userSettings.sharpCorners) 0.dp else 8.dp))
                                    .clickable { viewModel.setAiProvider(code) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = chipTextColor,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Theme Card: OLED black or custom (v5, exactly two themes)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cardCorner)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Theme",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val resolvedTheme = ThemeSelection.resolve(userSettings.themePalette)
                    OptionSelectorRow(
                        options = listOf(ThemeSelection.OLED_BLACK, ThemeSelection.CUSTOM),
                        currentSelected = resolvedTheme,
                        sharpCorners = userSettings.sharpCorners,
                        onSelect = { viewModel.setThemePalette(it) }
                    )

                    if (resolvedTheme == ThemeSelection.CUSTOM) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "BG" to userSettings.customBgColor,
                                "ACCENT" to userSettings.customAccentColor,
                                "TEXT" to userSettings.customTextColor
                            ).forEach { (label, hex) ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .border(1.dp, KernDarkSurfaceBorder, RoundedCornerShape(if (userSettings.sharpCorners) 0.dp else 8.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .background(parseHexColor(hex, Color.Black))
                                            .border(1.dp, KernDarkSurfaceBorder)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "$label $hex",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showCustomThemeDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(cardCorner),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("EDIT CUSTOM COLORS", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Normal Mode Layout & Alignments Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cardCorner)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.AlignHorizontalLeft, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Normal Mode Layout & Alignment",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Clock Header Alignment", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OptionSelectorRow(
                        options = listOf("LEFT", "CENTER", "RIGHT"),
                        currentSelected = userSettings.clockAlignment,
                        sharpCorners = userSettings.sharpCorners,
                        onSelect = { viewModel.setClockAlignment(it) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "App Search List Alignment", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OptionSelectorRow(
                        options = listOf("LEFT", "CENTER", "RIGHT"),
                        currentSelected = userSettings.appListAlignment,
                        sharpCorners = userSettings.sharpCorners,
                        onSelect = { viewModel.setAppListAlignment(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Font & Typography Preferences Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cardCorner)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Typography & Font Sizes",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Font Family Style", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OptionSelectorRow(
                        options = listOf("MONOSPACE", "SANS_SERIF", "SERIF", "CURSIVE", "DEFAULT"),
                        currentSelected = userSettings.fontStyle,
                        sharpCorners = userSettings.sharpCorners,
                        onSelect = { viewModel.setFontStyle(it) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Clock Display Size", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OptionSelectorRow(
                        options = listOf("SMALL", "MEDIUM", "LARGE"),
                        currentSelected = userSettings.clockFontSize,
                        sharpCorners = userSettings.sharpCorners,
                        onSelect = { viewModel.setClockFontSize(it) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "App List Font Size", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OptionSelectorRow(
                        options = listOf("SMALL", "MEDIUM", "LARGE"),
                        currentSelected = userSettings.appListFontSize,
                        sharpCorners = userSettings.sharpCorners,
                        onSelect = { viewModel.setAppListFontSize(it) }
                    )

                    SettingToggleRow(
                        title = "Sharp 0.dp Corners (Terminal Aesthetic)",
                        subtitle = "Remove rounded corners from buttons, cards, and dialogs",
                        checked = userSettings.sharpCorners,
                        onCheckedChange = { viewModel.toggleSharpCorners(it) }
                    )

                    SettingToggleRow(
                        title = "Show Home Screen Clock",
                        subtitle = "Display clock and date header on top of the home screen",
                        checked = userSettings.showClock,
                        onCheckedChange = { viewModel.toggleShowClock(it) }
                    )

                    SettingToggleRow(
                        title = "Use 24-Hour Clock Format",
                        subtitle = "Format clock time as 24h (14:30) vs 12h (2:30 PM)",
                        checked = userSettings.clockFormat24h,
                        onCheckedChange = { viewModel.toggleClock24h(it) }
                    )

                    SettingToggleRow(
                        title = "Display Date Subtitle",
                        subtitle = "Show current day and date beneath clock display",
                        checked = userSettings.showDate,
                        onCheckedChange = { viewModel.toggleShowDate(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Swipe Gestures Shortcut Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(cardCorner)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Gesture, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Swipe Gestures App Shortcuts",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Swipe Left
                    val leftAppLabel = installedApps.find { it.packageName == userSettings.swipeLeftPackage }?.label ?: if (userSettings.swipeLeftPackage.isBlank()) "None (Disabled)" else userSettings.swipeLeftPackage
                    SettingToggleRow(
                        title = "Swipe Left App: $leftAppLabel",
                        subtitle = "Tap to choose app for left swipe gesture",
                        checked = false,
                        showSwitch = false,
                        onClick = { pickingGestureSide = "LEFT" }
                    )

                    // Swipe Right
                    val rightAppLabel = installedApps.find { it.packageName == userSettings.swipeRightPackage }?.label ?: if (userSettings.swipeRightPackage.isBlank()) "None (Disabled)" else userSettings.swipeRightPackage
                    SettingToggleRow(
                        title = "Swipe Right App: $rightAppLabel",
                        subtitle = "Tap to choose app for right swipe gesture",
                        checked = false,
                        showSwitch = false,
                        onClick = { pickingGestureSide = "RIGHT" }
                    )
                }
            }

            val legacyNoteCount by viewModel.legacyNoteCount.collectAsState()
            if (legacyNoteCount > 0) {
                Spacer(modifier = Modifier.height(12.dp))
                LegacyNotesExportCard(
                    noteCount = legacyNoteCount,
                    cardCorner = cardCorner,
                    exportText = { viewModel.legacyNotesExportText() }
                )
            }

            Spacer(modifier = Modifier.height(140.dp))
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    showSwitch: Boolean = true,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (onClick != null) onClick()
                else onCheckedChange?.invoke(!checked)
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(color = KernTextSecondary, fontSize = 11.sp)
            )
        }
        if (showSwitch) {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.surface,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                    uncheckedThumbColor = KernTextSecondary,
                    uncheckedTrackColor = KernDarkSurfaceBorder
                )
            )
        }
    }
}

@Composable
fun OptionSelectorRow(
    options: List<String>,
    currentSelected: String,
    sharpCorners: Boolean,
    onSelect: (String) -> Unit
) {
    val cornerRadius = if (sharpCorners) 0.dp else 8.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { option ->
            val isSelected = currentSelected.equals(option, ignoreCase = true)
            val bg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
            val textCol = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(bg)
                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else KernDarkSurfaceBorder, RoundedCornerShape(cornerRadius))
                    .clickable { onSelect(option) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.uppercase(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = textCol,
                        fontSize = 11.sp
                    )
                )
            }
        }
    }
}

@Composable
fun LegacyNotesExportCard(
    noteCount: Int,
    cardCorner: androidx.compose.ui.unit.Dp,
    exportText: suspend () -> String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val saveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = exportText()
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(text.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cardCorner)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Legacy Notes ($noteCount)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Notes from Kern 1.0.3 were preserved during the v5 upgrade. Export them as text; the notes feature itself is gone.",
                style = MaterialTheme.typography.labelSmall.copy(color = KernTextSecondary, fontSize = 12.sp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        scope.launch {
                            val text = exportText()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Kern legacy notes")
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export legacy notes"))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(cardCorner)
                ) {
                    Text("SHARE EXPORT", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Button(
                    onClick = { saveLauncher.launch("kern-legacy-notes.txt") },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(cardCorner)
                ) {
                    Text("SAVE TO FILE", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
