package com.kern.launcher.search.engine

import android.provider.Settings
import com.kern.launcher.command.CommandRegistry
import com.kern.launcher.command.builtin.CalculatorEvaluator
import com.kern.launcher.command.parser.CommandParser
import com.kern.launcher.command.parser.InputTokenizer
import com.kern.launcher.model.AppInfo
import com.kern.launcher.model.Command
import com.kern.launcher.model.SearchResult
import com.kern.launcher.model.SearchResultType
import com.kern.launcher.search.ranking.SearchRanker

private data class SystemSettingOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val action: String,
    val keywords: List<String>
)

private val SYSTEM_SETTINGS_OPTIONS = listOf(
    SystemSettingOption("set_wellbeing", "Digital Wellbeing & Screen Time", "App timers, screen time dashboard & parental controls", "com.google.android.apps.wellbeing.action.WELLBEING_DASHBOARD", listOf("wellbeing", "digitalwellbeing", "screentime", "screen time", "app timer", "parental", "usage")),
    SystemSettingOption("set_dns", "Private DNS Settings", "Configure Private DNS provider & mode", "android.settings.DNS_SETTINGS", listOf("dns", "privatedns", "private dns", "adguard", "cloudflare")),
    SystemSettingOption("set_vpn", "VPN Settings", "Configure Virtual Private Network profiles", Settings.ACTION_VPN_SETTINGS, listOf("vpn", "proxy")),
    SystemSettingOption("set_wifi", "Wi-Fi Settings", "Manage Wi-Fi networks & connections", Settings.ACTION_WIFI_SETTINGS, listOf("wifi", "wlan", "internet")),
    SystemSettingOption("set_bluetooth", "Bluetooth Settings", "Pair & manage Bluetooth devices", Settings.ACTION_BLUETOOTH_SETTINGS, listOf("bluetooth", "bt")),
    SystemSettingOption("set_display", "Display & Brightness", "Adjust screen brightness, font, & dark mode", Settings.ACTION_DISPLAY_SETTINGS, listOf("display", "screen", "brightness", "font")),
    SystemSettingOption("set_sound", "Sound & Vibration", "Volume, ringtones, & silent mode", Settings.ACTION_SOUND_SETTINGS, listOf("sound", "volume", "audio", "vibration", "ringtone")),
    SystemSettingOption("set_dnd", "Do Not Disturb (DND)", "Configure DND schedules & priority notifications", Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS, listOf("dnd", "do not disturb", "silent")),
    SystemSettingOption("set_battery", "Battery & Power", "Battery usage, battery saver & charging", Settings.ACTION_BATTERY_SAVER_SETTINGS, listOf("battery", "power", "saver", "charge")),
    SystemSettingOption("set_storage", "Storage Settings", "Manage internal storage & SD card", Settings.ACTION_INTERNAL_STORAGE_SETTINGS, listOf("storage", "memory", "sdcard")),
    SystemSettingOption("set_location", "Location & GPS", "Location permissions & GPS mode", Settings.ACTION_LOCATION_SOURCE_SETTINGS, listOf("location", "gps")),
    SystemSettingOption("set_apps", "Applications Manager", "Installed apps & app permissions", Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS, listOf("apps", "applications", "manager")),
    SystemSettingOption("set_default_apps", "Default Applications", "Choose default browser, launcher & assistant", Settings.ACTION_HOME_SETTINGS, listOf("default", "defaultapps", "browser", "home")),
    SystemSettingOption("set_notifications", "Notifications Settings", "Notification history, banners & lockscreen notifs", Settings.ACTION_ALL_APPS_NOTIFICATION_SETTINGS, listOf("notif", "notification", "banner")),
    SystemSettingOption("set_nfc", "NFC & Contactless", "NFC & contactless payments settings", Settings.ACTION_NFC_SETTINGS, listOf("nfc", "pay", "contactless")),
    SystemSettingOption("set_hotspot", "Hotspot & Tethering", "Mobile hotspot, USB tethering & network", Settings.ACTION_WIRELESS_SETTINGS, listOf("hotspot", "tethering", "wireless", "network", "cellular")),
    SystemSettingOption("set_developer", "Developer Options", "USB debugging, OEM unlock & advanced tools", Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS, listOf("developer", "dev", "debugging", "usb")),
    SystemSettingOption("set_security", "Security & Privacy", "Screen lock, fingerprint, & privacy permissions", Settings.ACTION_SECURITY_SETTINGS, listOf("security", "privacy", "lockscreen", "fingerprint")),
    SystemSettingOption("set_accounts", "Accounts & Sync", "Manage Google accounts & data auto-sync", Settings.ACTION_SYNC_SETTINGS, listOf("accounts", "sync", "google")),
    SystemSettingOption("set_date", "Date & Time", "Timezone & automatic clock sync", Settings.ACTION_DATE_SETTINGS, listOf("date", "time", "clock")),
    SystemSettingOption("set_language", "Language & Input", "System languages & physical/virtual keyboards", Settings.ACTION_LOCALE_SETTINGS, listOf("language", "locale", "keyboard", "input")),
    SystemSettingOption("set_accessibility", "Accessibility", "Screen readers, magnification & accessibility", Settings.ACTION_ACCESSIBILITY_SETTINGS, listOf("accessibility", "vision", "talkback")),
    SystemSettingOption("set_airplane", "Airplane Mode", "Network flight mode toggle", Settings.ACTION_AIRPLANE_MODE_SETTINGS, listOf("airplane", "flight", "mode")),
    SystemSettingOption("set_about", "About Phone", "Device info, Android version & build number", Settings.ACTION_DEVICE_INFO_SETTINGS, listOf("about", "phone", "device", "version", "system info")),
    SystemSettingOption("set_cast", "Cast & Screen Mirroring", "Wireless display, Smart View & screen cast", Settings.ACTION_CAST_SETTINGS, listOf("cast", "mirror", "screen mirror", "smartview")),
    SystemSettingOption("set_main", "Main System Settings", "Open full phone Settings app", Settings.ACTION_SETTINGS, listOf("main", "all", "system", "settings"))
)

private val MEDIA_HOSTS = listOf(
    "youtube.com", "youtu.be", "tiktok.com", "instagram.com", "twitter.com",
    "x.com", "reddit.com", "v.redd.it", "facebook.com", "soundcloud.com", "twitch.tv"
)

class SearchEngine {

    fun search(
        query: String,
        apps: List<AppInfo>,
        hiddenPackageNames: Set<String> = emptySet()
    ): List<SearchResult> {
        val trimmed = query.trim()
        val results = mutableListOf<SearchResult>()
        val visibleApps = apps.filter { it.packageName !in hiddenPackageNames }
        val hiddenApps = apps.filter { it.packageName in hiddenPackageNames }

        if (trimmed.isEmpty()) {
            return visibleApps.map { app ->
                SearchResult(
                    id = "app_${app.packageName}",
                    type = SearchResultType.APP,
                    title = app.label,
                    subtitle = "",
                    iconPackage = app.packageName,
                    iconVersionCode = app.versionCode,
                    actionCommand = Command.AppLaunch(app),
                    score = SearchRanker.calculateScore(app, "")
                )
            }.sortedByDescending { it.score }
        }

        // Inline calculator: "24 * 7", "(12 + 8) / 4", "2^8"
        CalculatorEvaluator.evaluate(trimmed)?.let { result ->
            results.add(
                SearchResult(
                    id = "calculator",
                    type = SearchResultType.CALCULATOR_RESULT,
                    title = "= $result",
                    subtitle = "$trimmed  (Enter copies result)",
                    actionCommand = Command.Calculator(trimmed, result),
                    score = 5000.0
                )
            )
        }

        val tokenized = InputTokenizer.tokenize(trimmed)
        val keyword = tokenized.keyword

        // dl [link]: explicit link, or bare dl downloads the clipboard.
        // Clipboard is read at execution time, never here, so search stays pure.
        if (keyword == "dl") {
            val targetUrl = tokenized.args.trim()
            results.add(
                SearchResult(
                    id = "builtin_download",
                    type = SearchResultType.BUILTIN_COMMAND,
                    title = "Download Media",
                    subtitle = if (targetUrl.isNotBlank()) targetUrl else "Download from clipboard",
                    actionCommand = Command.MediaDownload(targetUrl),
                    score = 4500.0
                )
            )
            return results.sortedByDescending { it.score }
        }

        // Direct URI / deep link.
        if (trimmed.contains("://")) {
            results.add(
                SearchResult(
                    id = "deeplink_uri",
                    type = SearchResultType.BUILTIN_COMMAND,
                    title = "Execute Deep Link: $trimmed",
                    subtitle = "Open custom app URI scheme",
                    actionCommand = Command.DeepLinkUri(trimmed, "Deep Link"),
                    score = 3000.0
                )
            )
            val lower = trimmed.lowercase()
            if (MEDIA_HOSTS.any { lower.contains(it) } || lower.startsWith("http://") || lower.startsWith("https://")) {
                results.add(
                    SearchResult(
                        id = "deeplink_download",
                        type = SearchResultType.BUILTIN_COMMAND,
                        title = "Download with yt-dlp",
                        subtitle = "Send link to downloader: $trimmed",
                        actionCommand = Command.MediaDownload(trimmed),
                        score = 2950.0
                    )
                )
            }
            return results.sortedByDescending { it.score }
        }

        fun builtin(id: String, title: String, subtitle: String, command: Command, score: Double) {
            results.add(SearchResult(id, SearchResultType.BUILTIN_COMMAND, title, subtitle, actionCommand = command, score = score))
        }

        when (keyword) {
            "pref", "conf" -> builtin(
                "builtin_settings", "Kern Launcher Preferences",
                "Open theme, font & preferences config", Command.OpenSettings, 4000.0
            )
            "help", "?" -> builtin(
                "builtin_help", "Kern Command Manual (Help)",
                "Usage manual & command syntax", Command.Help, 2500.0
            )
            "hidden" -> builtin(
                "builtin_hidden", "Hidden Applications (${hiddenApps.size} Hidden)",
                "View and unhide hidden applications", Command.ShowHiddenApps, 2500.0
            )
            "set" -> {
                val subQuery = tokenized.args.trim().lowercase()
                val options = if (subQuery.isBlank()) {
                    SYSTEM_SETTINGS_OPTIONS
                } else {
                    SYSTEM_SETTINGS_OPTIONS.filter { option ->
                        option.title.lowercase().contains(subQuery) ||
                            option.subtitle.lowercase().contains(subQuery) ||
                            option.keywords.any { it.contains(subQuery) }
                    }
                }
                var score = if (subQuery.isNotBlank()) 4500.0 else 3800.0
                options.forEach { option ->
                    builtin(
                        option.id, "System Setting: ${option.title}", option.subtitle,
                        Command.SystemSettingsPage(option.action, option.title), score
                    )
                    score -= 1.0
                }
            }
            "info", "hide" -> {
                val targetArg = tokenized.args
                val matching = if (targetArg.isBlank()) {
                    visibleApps
                } else {
                    visibleApps.filter { SearchRanker.calculateScore(it, targetArg) > 0 }
                }
                matching.take(5).forEach { app ->
                    val isInfo = keyword == "info"
                    results.add(
                        SearchResult(
                            id = "${keyword}_${app.packageName}",
                            type = SearchResultType.BUILTIN_COMMAND,
                            title = if (isInfo) "App Info: ${app.label}" else "Hide App: ${app.label}",
                            subtitle = if (isInfo) "Open system settings for ${app.label}" else "Hide application from search",
                            iconPackage = app.packageName,
                            iconVersionCode = app.versionCode,
                            actionCommand = if (isInfo) {
                                Command.AppInfoSettings(app.packageName, app.label)
                            } else {
                                Command.HideApp(app)
                            },
                            score = if (isInfo) 2300.0 else 2200.0
                        )
                    )
                }
            }
            "unhide" -> {
                val targetArg = tokenized.args
                val matching = if (targetArg.isBlank()) {
                    hiddenApps
                } else {
                    hiddenApps.filter { it.lowercaseLabel.contains(targetArg.lowercase()) }
                }
                matching.forEach { app ->
                    results.add(
                        SearchResult(
                            id = "unhide_${app.packageName}",
                            type = SearchResultType.BUILTIN_COMMAND,
                            title = "Unhide App: ${app.label}",
                            subtitle = "Make application visible in search again",
                            iconPackage = app.packageName,
                            iconVersionCode = app.versionCode,
                            actionCommand = Command.UnhideApp(app.packageName, app.label),
                            score = 2200.0
                        )
                    )
                }
            }
            "timer" -> builtin(
                "builtin_timer", "Timer",
                if (tokenized.args.isBlank()) "Start 1m timer" else "Set timer '${tokenized.args}'",
                CommandParser.parse(trimmed), 1500.0
            )
            else -> {
                // Deep-search providers come from the one registry table.
                CommandRegistry.providerByKeyword(keyword)?.let { provider ->
                    builtin(
                        id = "builtin_${provider.id}",
                        title = provider.title,
                        subtitle = if (tokenized.args.isBlank()) {
                            "Launch ${provider.title}"
                        } else {
                            "Search '${tokenized.args}' on ${provider.title}"
                        },
                        command = Command.ProviderSearch(provider.id, tokenized.args),
                        score = 1500.0
                    )
                }
            }
        }

        // App matches.
        visibleApps.forEach { app ->
            val score = SearchRanker.calculateScore(app, trimmed)
            if (score > 0) {
                results.add(
                    SearchResult(
                        id = "app_${app.packageName}",
                        type = SearchResultType.APP,
                        title = app.label,
                        subtitle = "",
                        iconPackage = app.packageName,
                        iconVersionCode = app.versionCode,
                        actionCommand = Command.AppLaunch(app),
                        score = score
                    )
                )
            }
        }

        // Web-search fallback when nothing built-in claimed the query.
        val claimed = results.any {
            it.type == SearchResultType.BUILTIN_COMMAND &&
                (it.id.startsWith("builtin_") || it.id.startsWith("set_") ||
                    it.id.startsWith("hide_") || it.id.startsWith("unhide_") || it.id.startsWith("info_"))
        }
        if (!claimed) {
            results.add(
                SearchResult(
                    id = "fallback_search",
                    type = SearchResultType.BUILTIN_COMMAND,
                    title = "Search Web: '$trimmed'",
                    subtitle = "Search with Google",
                    actionCommand = Command.ProviderSearch("google", trimmed),
                    score = 10.0
                )
            )
        }

        return results.sortedByDescending { it.score }
    }
}
