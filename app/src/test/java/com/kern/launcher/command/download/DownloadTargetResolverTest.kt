package com.kern.launcher.command.download

import org.junit.Assert.assertEquals
import org.junit.Test

class DownloadTargetResolverTest {

    @Test
    fun explicitLinkWinsOverClipboard() {
        val target = DownloadTargetResolver.resolve(
            explicit = "https://youtu.be/explicit",
            clipboard = "https://youtu.be/clipboard"
        )
        assertEquals(
            DownloadTarget.Url("https://youtu.be/explicit", DownloadTarget.Source.EXPLICIT),
            target
        )
    }

    @Test
    fun clipboardLinkDownloadsImmediately() {
        val target = DownloadTargetResolver.resolve(null, "https://youtu.be/abc123")
        assertEquals(
            DownloadTarget.Url("https://youtu.be/abc123", DownloadTarget.Source.CLIPBOARD),
            target
        )
    }

    @Test
    fun linkEmbeddedInCopiedTextIsExtracted() {
        val target = DownloadTargetResolver.resolve(
            explicit = "",
            clipboard = "watch this https://www.youtube.com/watch?v=abc123&t=42s later"
        )
        assertEquals(
            DownloadTarget.Url(
                "https://www.youtube.com/watch?v=abc123&t=42s",
                DownloadTarget.Source.CLIPBOARD
            ),
            target
        )
    }

    @Test
    fun trailingSentencePunctuationIsNotPartOfTheLink() {
        val target = DownloadTargetResolver.resolve(
            explicit = null,
            clipboard = "(https://youtu.be/abc123)."
        )
        assertEquals(
            DownloadTarget.Url("https://youtu.be/abc123", DownloadTarget.Source.CLIPBOARD),
            target
        )
    }

    @Test
    fun balancedParenthesesInLinkAreKept() {
        val target = DownloadTargetResolver.resolve(
            explicit = null,
            clipboard = "https://en.wikipedia.org/wiki/Kern_(launcher)"
        )
        assertEquals(
            DownloadTarget.Url(
                "https://en.wikipedia.org/wiki/Kern_(launcher)",
                DownloadTarget.Source.CLIPBOARD
            ),
            target
        )
    }

    @Test
    fun nonLinkClipboardTextBecomesDownloadQuery() {
        val target = DownloadTargetResolver.resolve(null, "  lofi   beats\n to study  ")
        assertEquals(
            DownloadTarget.Query("lofi beats to study", DownloadTarget.Source.CLIPBOARD),
            target
        )
    }

    @Test
    fun explicitQueryWinsOverClipboardLink() {
        val target = DownloadTargetResolver.resolve("daft punk live", "https://youtu.be/abc123")
        assertEquals(
            DownloadTarget.Query("daft punk live", DownloadTarget.Source.EXPLICIT),
            target
        )
    }

    @Test
    fun emptyAndBlankResolveToEmpty() {
        assertEquals(DownloadTarget.Empty, DownloadTargetResolver.resolve(null, null))
        assertEquals(DownloadTarget.Empty, DownloadTargetResolver.resolve("", "   \n  "))
        assertEquals(DownloadTarget.Empty, DownloadTargetResolver.resolve("  ", null))
    }
}
