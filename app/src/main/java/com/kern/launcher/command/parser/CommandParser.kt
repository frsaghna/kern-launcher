package com.kern.launcher.command.parser

import com.kern.launcher.command.CommandRegistry
import com.kern.launcher.model.Command

object CommandParser {

    fun parse(input: String): Command {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return Command.Unknown("")

        val tokenized = InputTokenizer.tokenize(trimmed)

        CommandRegistry.providerByKeyword(tokenized.keyword)?.let { provider ->
            return Command.ProviderSearch(provider.id, tokenized.args)
        }

        return when (tokenized.keyword) {
            "help", "?" -> Command.Help
            "hidden" -> Command.ShowHiddenApps
            "dl" -> Command.MediaDownload(url = tokenized.args)
            "timer" -> Command.Timer(
                durationSeconds = parseDurationSeconds(tokenized.args),
                rawInput = tokenized.args
            )
            "pref", "conf" -> Command.OpenSettings
            else -> {
                if (trimmed.contains("://")) {
                    Command.DeepLinkUri(trimmed, "Open Deep Link")
                } else {
                    Command.Unknown(tokenized.raw)
                }
            }
        }
    }

    fun parseDurationSeconds(arg: String): Int {
        val clean = arg.lowercase().trim()
        if (clean.isEmpty()) return 60

        val numberPart = clean.filter { it.isDigit() }.toIntOrNull() ?: 1
        return when {
            clean.endsWith("h") || clean.endsWith("hr") || clean.endsWith("hours") -> numberPart * 3600
            clean.endsWith("m") || clean.endsWith("min") || clean.endsWith("minutes") -> numberPart * 60
            clean.endsWith("s") || clean.endsWith("sec") || clean.endsWith("seconds") -> numberPart
            else -> numberPart * 60
        }
    }
}
