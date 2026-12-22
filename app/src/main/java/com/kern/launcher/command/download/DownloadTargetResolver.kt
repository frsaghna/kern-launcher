package com.kern.launcher.command.download

/**
 * What `dl` should download, resolved from the explicit argument and,
 * only when there is none, the clipboard. Pure: no Android types, so the
 * whole decision is unit-testable and SearchEngine never reads clipboard.
 */
sealed interface DownloadTarget {
    enum class Source { EXPLICIT, CLIPBOARD }

    data class Url(val value: String, val source: Source) : DownloadTarget
    data class Query(val value: String, val source: Source) : DownloadTarget
    data object Empty : DownloadTarget
}

object DownloadTargetResolver {

    private val URL_REGEX = Regex("""https?://[^\s<>"']+""", RegexOption.IGNORE_CASE)
    private val WHITESPACE = Regex("""\s+""")

    /**
     * Explicit argument always wins and the clipboard is not consulted.
     * Clipboard text with a link anywhere in it resolves to that link;
     * clipboard text without a link is a download query (yt-dlp search).
     */
    fun resolve(explicit: String?, clipboard: String?): DownloadTarget {
        explicit?.trim()?.takeIf { it.isNotEmpty() }?.let {
            return classify(it, DownloadTarget.Source.EXPLICIT)
        }
        clipboard?.trim()?.takeIf { it.isNotEmpty() }?.let {
            return classify(it, DownloadTarget.Source.CLIPBOARD)
        }
        return DownloadTarget.Empty
    }

    private fun classify(text: String, source: DownloadTarget.Source): DownloadTarget {
        extractUrl(text)?.let { return DownloadTarget.Url(it, source) }
        return DownloadTarget.Query(text.replace(WHITESPACE, " "), source)
    }

    /** First http(s) URL in [text], minus sentence punctuation stuck to it. */
    fun extractUrl(text: String): String? {
        var url = URL_REGEX.find(text)?.value ?: return null
        while (url.isNotEmpty()) {
            val last = url.last()
            val drop = when (last) {
                '.', ',', ';', ':', '!', '?' -> true
                ')' -> url.count { it == ')' } > url.count { it == '(' }
                ']' -> url.count { it == ']' } > url.count { it == '[' }
                '}' -> url.count { it == '}' } > url.count { it == '{' }
                else -> false
            }
            if (!drop) break
            url = url.dropLast(1)
        }
        return url.takeIf { it.contains("://") && it.length > it.indexOf("://") + 3 }
    }
}
