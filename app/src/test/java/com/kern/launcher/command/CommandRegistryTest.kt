package com.kern.launcher.command

import com.kern.launcher.command.parser.CommandParser
import com.kern.launcher.model.Command
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CommandRegistryTest {

    @Test
    fun everyProviderKeywordParsesToThatProvider() {
        CommandRegistry.providers.forEach { provider ->
            val parsed = CommandParser.parse("${provider.keyword} hello world")
            assertTrue("${provider.keyword} should parse as provider search", parsed is Command.ProviderSearch)
            assertEquals(provider.id, (parsed as Command.ProviderSearch).providerId)
            assertEquals("hello world", parsed.query)
        }
    }

    @Test
    fun providerKeywordsAreUnique() {
        val keywords = CommandRegistry.providers.map { it.keyword }
        assertEquals(keywords.size, keywords.distinct().size)
    }

    @Test
    fun helpSpecsCoverEveryProvider() {
        val usages = CommandRegistry.specs.map { it.usage }
        CommandRegistry.providers.forEach { provider ->
            assertTrue(
                "help should list ${provider.keyword}",
                usages.any { it.startsWith(provider.keyword + " ") }
            )
        }
    }

    @Test
    fun aiIsChatGptProvider() {
        val ai = CommandRegistry.providerByKeyword("ai")
        assertEquals("ChatGPT", ai?.title)
    }
}
