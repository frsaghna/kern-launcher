package com.kern.launcher.command.executor

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.kern.launcher.command.CommandRegistry
import com.kern.launcher.data.repository.AppRepository
import com.kern.launcher.data.repository.CommandHistoryRepository
import com.kern.launcher.data.repository.HiddenAppRepository
import com.kern.launcher.model.Command
import com.kern.launcher.service.intent.IntentFactory

class CommandExecutor(
    private val context: Context,
    private val appRepository: AppRepository,
    private val historyRepository: CommandHistoryRepository,
    private val hiddenAppRepository: HiddenAppRepository
) {
    suspend fun execute(
        command: Command,
        onOpenSettings: () -> Unit = {},
        onOpenHelp: () -> Unit = {},
        onOpenHiddenApps: () -> Unit = {}
    ): Boolean {
        return try {
            when (command) {
                is Command.AppLaunch -> {
                    val intent = IntentFactory.createAppLaunchIntent(context, command.app)
                    if (intent != null) {
                        try {
                            context.startActivity(intent)
                            appRepository.incrementAppUsage(command.app.packageName, command.app.activityName)
                            historyRepository.recordCommand(command.app.label)
                            true
                        } catch (e: Exception) {
                            Toast.makeText(context, "App '${command.app.label}' is no longer installed", Toast.LENGTH_SHORT).show()
                            false
                        }
                    } else {
                        Toast.makeText(context, "App '${command.app.label}' is no longer installed", Toast.LENGTH_SHORT).show()
                        false
                    }
                }
                is Command.ProviderSearch -> {
                    val provider = CommandRegistry.providerById(command.providerId)
                    if (provider == null) {
                        false
                    } else {
                        context.startActivity(IntentFactory.createProviderIntent(context, provider, command.query))
                        historyRepository.recordCommand(
                            if (command.query.isNotBlank()) "${provider.keyword} ${command.query}" else provider.keyword
                        )
                        true
                    }
                }
                is Command.SystemSettingsPage -> {
                    try {
                        context.startActivity(IntentFactory.createSystemSettingsPageIntent(context, command.action))
                        historyRepository.recordCommand("set ${command.pageTitle}")
                        true
                    } catch (e: Exception) {
                        Toast.makeText(context, "Could not open settings page '${command.pageTitle}'", Toast.LENGTH_SHORT).show()
                        false
                    }
                }
                is Command.DeepLinkUri -> {
                    try {
                        context.startActivity(IntentFactory.createDeepLinkUriIntent(command.uriString))
                        historyRepository.recordCommand(command.uriString)
                        true
                    } catch (e: Exception) {
                        Toast.makeText(context, "No app found to open deep link: ${command.uriString}", Toast.LENGTH_SHORT).show()
                        false
                    }
                }
                is Command.MediaDownload -> {
                    if (command.url.isBlank()) {
                        Toast.makeText(context, "Usage: dl <link>", Toast.LENGTH_SHORT).show()
                        false
                    } else {
                        context.startActivity(IntentFactory.createDownloadIntent(context, command.url))
                        historyRepository.recordCommand("dl ${command.url}")
                        true
                    }
                }
                is Command.Calculator -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Kern calculator", command.result))
                    Toast.makeText(context, "Copied ${command.result}", Toast.LENGTH_SHORT).show()
                    historyRepository.recordCommand(command.expression)
                    true
                }
                is Command.Timer -> executeTimer(command)
                is Command.AppInfoSettings -> {
                    try {
                        context.startActivity(IntentFactory.createAppInfoIntent(command.packageName))
                        historyRepository.recordCommand("info ${command.appLabel}")
                        true
                    } catch (e: Exception) {
                        Toast.makeText(context, "App '${command.appLabel}' is no longer installed", Toast.LENGTH_SHORT).show()
                        false
                    }
                }
                is Command.HideApp -> {
                    hiddenAppRepository.hideApp(command.app.packageName, command.app.label)
                    Toast.makeText(context, "App '${command.app.label}' is now hidden.", Toast.LENGTH_SHORT).show()
                    historyRepository.recordCommand("hide ${command.app.label}")
                    true
                }
                is Command.UnhideApp -> {
                    hiddenAppRepository.unhideApp(command.packageName)
                    Toast.makeText(context, "App '${command.label}' is now visible.", Toast.LENGTH_SHORT).show()
                    historyRepository.recordCommand("unhide ${command.label}")
                    true
                }
                is Command.ShowHiddenApps -> {
                    onOpenHiddenApps()
                    true
                }
                is Command.OpenSettings -> {
                    onOpenSettings()
                    true
                }
                is Command.Help -> {
                    onOpenHelp()
                    true
                }
                is Command.Unknown -> {
                    if (command.rawQuery.isNotBlank()) {
                        val google = CommandRegistry.providerById("google")!!
                        context.startActivity(IntentFactory.createProviderIntent(context, google, command.rawQuery))
                        historyRepository.recordCommand(command.rawQuery)
                        true
                    } else {
                        false
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to execute command: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            false
        }
    }

    private suspend fun executeTimer(command: Command.Timer): Boolean {
        try {
            context.startActivity(IntentFactory.createTimerIntent(command.durationSeconds, command.rawInput))
            Toast.makeText(context, "Timer set for ${command.rawInput}", Toast.LENGTH_SHORT).show()
            historyRepository.recordCommand("timer ${command.rawInput}")
            return true
        } catch (e: Exception) {
            // fall through to explicit clock packages
        }
        val clockPackages = listOf(
            "com.sec.android.app.clockpackage",
            "com.google.android.deskclock",
            "com.android.deskclock"
        )
        for (pkg in clockPackages) {
            try {
                val intent = IntentFactory.createTimerIntent(command.durationSeconds, command.rawInput).apply {
                    setPackage(pkg)
                }
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                    Toast.makeText(context, "Timer set for ${command.rawInput}", Toast.LENGTH_SHORT).show()
                    historyRepository.recordCommand("timer ${command.rawInput}")
                    return true
                }
            } catch (e: Exception) {
                // try next package
            }
        }
        return try {
            IntentFactory.openClock(context)
            Toast.makeText(context, "Opened Clock app (${command.rawInput})", Toast.LENGTH_SHORT).show()
            historyRepository.recordCommand("timer ${command.rawInput}")
            true
        } catch (e: Exception) {
            Toast.makeText(context, "Could not launch Clock app", Toast.LENGTH_SHORT).show()
            false
        }
    }
}
