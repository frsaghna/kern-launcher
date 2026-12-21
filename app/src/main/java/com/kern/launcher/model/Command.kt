package com.kern.launcher.model

sealed class Command {
    data class AppLaunch(val app: AppInfo) : Command()

    /** Deep search via CommandRegistry.providers (g, yt, ai, map, ...). */
    data class ProviderSearch(val providerId: String, val query: String) : Command()

    data class MediaDownload(val url: String) : Command()
    data class DeepLinkUri(val uriString: String, val label: String) : Command()
    data class SystemSettingsPage(val action: String, val pageTitle: String) : Command()
    data class Timer(val durationSeconds: Int, val rawInput: String) : Command()
    data class Calculator(val expression: String, val result: String) : Command()
    data class HideApp(val app: AppInfo) : Command()
    data class UnhideApp(val packageName: String, val label: String) : Command()
    data class AppInfoSettings(val packageName: String, val appLabel: String) : Command()
    data object ShowHiddenApps : Command()
    data object OpenSettings : Command()
    data object Help : Command()
    data class Unknown(val rawQuery: String) : Command()
}
