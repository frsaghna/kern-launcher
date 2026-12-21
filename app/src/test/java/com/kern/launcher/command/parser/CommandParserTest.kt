package com.kern.launcher.command.parser

import com.kern.launcher.model.Command
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandParserTest {

    @Test
    fun testBuiltInCommandsWithValidArguments() {
        assertTrue(CommandParser.parse("help") is Command.Help)
        assertTrue(CommandParser.parse("?") is Command.Help)

        assertTrue(CommandParser.parse("hidden") is Command.ShowHiddenApps)

        assertTrue(CommandParser.parse("tui") is Command.Unknown)

        val ai = CommandParser.parse("ai summarize this text")
        assertTrue(ai is Command.ProviderSearch)
        assertEquals("ai", (ai as Command.ProviderSearch).providerId)
        assertEquals("summarize this text", ai.query)

        val dl = CommandParser.parse("dl https://youtu.be/dQw4w9WgXcQ")
        assertTrue(dl is Command.MediaDownload)
        assertEquals("https://youtu.be/dQw4w9WgXcQ", (dl as Command.MediaDownload).url)

        // log/LazyLogs special case was removed in v5
        assertTrue(CommandParser.parse("log buy groceries") is Command.Unknown)

        val map = CommandParser.parse("map central park")
        assertTrue(map is Command.ProviderSearch)
        assertEquals("central park", (map as Command.ProviderSearch).query)
        assertEquals("maps", (map as Command.ProviderSearch).providerId)

        val yt = CommandParser.parse("yt lofi hip hop")
        assertTrue(yt is Command.ProviderSearch)
        assertEquals("lofi hip hop", (yt as Command.ProviderSearch).query)
        assertEquals("youtube", (yt as Command.ProviderSearch).providerId)

        val spot = CommandParser.parse("spot daft punk")
        assertTrue(spot is Command.ProviderSearch)
        assertEquals("daft punk", (spot as Command.ProviderSearch).query)
        assertEquals("spotify", (spot as Command.ProviderSearch).providerId)

        val ps = CommandParser.parse("ps termux")
        assertTrue(ps is Command.ProviderSearch)
        assertEquals("termux", (ps as Command.ProviderSearch).query)
        assertEquals("playstore", (ps as Command.ProviderSearch).providerId)

        val gh = CommandParser.parse("gh torvalds")
        assertTrue(gh is Command.ProviderSearch)
        assertEquals("torvalds", (gh as Command.ProviderSearch).query)
        assertEquals("github", (gh as Command.ProviderSearch).providerId)

        val wiki = CommandParser.parse("wiki rust language")
        assertTrue(wiki is Command.ProviderSearch)
        assertEquals("rust language", (wiki as Command.ProviderSearch).query)
        assertEquals("wikipedia", (wiki as Command.ProviderSearch).providerId)

        val r = CommandParser.parse("r androiddev")
        assertTrue(r is Command.ProviderSearch)
        assertEquals("androiddev", (r as Command.ProviderSearch).query)
        assertEquals("reddit", (r as Command.ProviderSearch).providerId)

        val x = CommandParser.parse("x kotlin")
        assertTrue(x is Command.ProviderSearch)
        assertEquals("kotlin", (x as Command.ProviderSearch).query)
        assertEquals("twitter", (x as Command.ProviderSearch).providerId)

        val g = CommandParser.parse("g google query")
        assertTrue(g is Command.ProviderSearch)
        assertEquals("google query", (g as Command.ProviderSearch).query)
        assertEquals("google", (g as Command.ProviderSearch).providerId)

        val timer1 = CommandParser.parse("timer 5m")
        assertTrue(timer1 is Command.Timer)
        assertEquals(300, (timer1 as Command.Timer).durationSeconds)

        val timer2 = CommandParser.parse("timer 1h")
        assertTrue(timer2 is Command.Timer)
        assertEquals(3600, (timer2 as Command.Timer).durationSeconds)

        val timer3 = CommandParser.parse("timer 45s")
        assertTrue(timer3 is Command.Timer)
        assertEquals(45, (timer3 as Command.Timer).durationSeconds)

        assertTrue(CommandParser.parse("pref") is Command.OpenSettings)
        assertTrue(CommandParser.parse("conf") is Command.OpenSettings)

        val deepLink = CommandParser.parse("https://github.com/frsaghna/kern-launcher")
        assertTrue(deepLink is Command.DeepLinkUri)
        assertEquals("https://github.com/frsaghna/kern-launcher", (deepLink as Command.DeepLinkUri).uriString)
    }

    @Test
    fun testCommandsWithMissingArguments() {
        val ai = CommandParser.parse("ai")
        assertTrue(ai is Command.ProviderSearch)
        assertEquals("", (ai as Command.ProviderSearch).query)

        val dl = CommandParser.parse("dl")
        assertTrue(dl is Command.MediaDownload)
        assertEquals("", (dl as Command.MediaDownload).url)

        val g = CommandParser.parse("g")
        assertTrue(g is Command.ProviderSearch)
        assertEquals("", (g as Command.ProviderSearch).query)
        assertEquals("google", (g as Command.ProviderSearch).providerId)

        val timer = CommandParser.parse("timer")
        assertTrue(timer is Command.Timer)
        assertEquals(60, (timer as Command.Timer).durationSeconds)
    }

    @Test
    fun testUnknownCommand() {
        val cmd = CommandParser.parse("nonexistentcommand with some args")
        assertTrue(cmd is Command.Unknown)
        assertEquals("nonexistentcommand with some args", (cmd as Command.Unknown).rawQuery)
    }

    @Test
    fun testCommandWithTrailingWhitespace() {
        assertTrue(CommandParser.parse("help   \t  ") is Command.Help)
        val g = CommandParser.parse("g    test query   ")
        assertTrue(g is Command.ProviderSearch)
        assertEquals("test query", (g as Command.ProviderSearch).query)
        assertEquals("google", (g as Command.ProviderSearch).providerId)
    }

    @Test
    fun testCaseVariations() {
        assertTrue(CommandParser.parse("HELP") is Command.Help)
        assertTrue(CommandParser.parse("PREF") is Command.OpenSettings)
        assertTrue(CommandParser.parse("CONF") is Command.OpenSettings)
        val timer = CommandParser.parse("TIMER 10M")
        assertTrue(timer is Command.Timer)
        assertEquals(600, (timer as Command.Timer).durationSeconds)
    }
}
