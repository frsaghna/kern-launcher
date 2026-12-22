package com.kern.launcher.command

/**
 * Single source of truth for Kern's command surface (v5).
 * Parser, search, executor and the help manual all read from here,
 * so a command can never exist in one place and drift in another.
 */
object CommandRegistry {

    /** A deep-search target: keyword + query opens the app or its web search. */
    data class SearchProvider(
        val id: String,
        val keyword: String,
        val title: String,
        val packages: List<String>,
        /** URL template with %s for the URL-encoded query. Null = special-cased. */
        val searchUrlTemplate: String?,
        val homeUrl: String,
        /** Force this package for the search intent when set. */
        val searchPackage: String? = null,
        val description: String
    )

    val providers: List<SearchProvider> = listOf(
        SearchProvider(
            id = "ai", keyword = "ai", title = "ChatGPT",
            packages = listOf("com.openai.chatgpt"),
            searchUrlTemplate = "https://chatgpt.com/?q=%s",
            homeUrl = "https://chatgpt.com",
            description = "Ask ChatGPT (e.g. ai explain relativity)"
        ),
        SearchProvider(
            id = "google", keyword = "g", title = "Google Search",
            packages = listOf("com.google.android.googlequicksearchbox"),
            searchUrlTemplate = null, // ACTION_WEB_SEARCH handled in IntentFactory
            homeUrl = "https://www.google.com",
            description = "Search on Google"
        ),
        SearchProvider(
            id = "maps", keyword = "map", title = "Google Maps",
            packages = listOf("com.google.android.apps.maps"),
            searchUrlTemplate = "geo:0,0?q=%s",
            homeUrl = "https://maps.google.com",
            searchPackage = "com.google.android.apps.maps",
            description = "Search location or directions on Google Maps"
        ),
        SearchProvider(
            id = "youtube", keyword = "yt", title = "YouTube",
            packages = listOf("com.google.android.youtube"),
            searchUrlTemplate = "https://www.youtube.com/results?search_query=%s",
            homeUrl = "https://www.youtube.com",
            description = "Search videos on YouTube"
        ),
        SearchProvider(
            id = "spotify", keyword = "spot", title = "Spotify",
            packages = listOf("com.spotify.music", "com.spotify.tv.android"),
            searchUrlTemplate = "https://open.spotify.com/search/%s",
            homeUrl = "https://open.spotify.com",
            description = "Search music on Spotify"
        ),
        SearchProvider(
            id = "playstore", keyword = "ps", title = "Play Store",
            packages = listOf("com.android.vending"),
            searchUrlTemplate = "market://search?q=%s",
            homeUrl = "https://play.google.com",
            description = "Search apps on Play Store"
        ),
        SearchProvider(
            id = "github", keyword = "gh", title = "GitHub",
            packages = listOf("com.github.android"),
            searchUrlTemplate = "https://github.com/search?q=%s",
            homeUrl = "https://github.com",
            description = "Search repositories on GitHub"
        ),
        SearchProvider(
            id = "wikipedia", keyword = "wiki", title = "Wikipedia",
            packages = listOf("org.wikipedia"),
            searchUrlTemplate = "https://en.wikipedia.org/wiki/Special:Search?search=%s",
            homeUrl = "https://en.wikipedia.org",
            description = "Search articles on Wikipedia"
        ),
        SearchProvider(
            id = "reddit", keyword = "r", title = "Reddit",
            packages = listOf("com.reddit.frontpage"),
            searchUrlTemplate = "https://www.reddit.com/search/?q=%s",
            homeUrl = "https://www.reddit.com",
            description = "Search posts/subreddits on Reddit"
        ),
        SearchProvider(
            id = "twitter", keyword = "x", title = "X / Twitter",
            packages = listOf("com.twitter.android", "com.twitter.android.lite"),
            searchUrlTemplate = "https://twitter.com/search?q=%s",
            homeUrl = "https://x.com",
            description = "Search posts on X / Twitter"
        )
    )

    fun providerByKeyword(keyword: String): SearchProvider? =
        providers.firstOrNull { it.keyword == keyword }

    fun providerById(id: String): SearchProvider? =
        providers.firstOrNull { it.id == id }

    /** One help-manual row. Sections render in list order. */
    data class CommandSpec(
        val usage: String,
        val description: String,
        val section: String
    )

    const val SECTION_SYSTEM = "LAUNCHER & SYSTEM"
    const val SECTION_SEARCH = "SEARCH & DEEP LINKS"

    val specs: List<CommandSpec> = buildList {
        add(CommandSpec("pref / conf", "Open launcher preferences (theme, fonts, clock, gestures)", SECTION_SYSTEM))
        add(CommandSpec("? / help", "Display this help manual", SECTION_SYSTEM))
        add(CommandSpec("set <query>", "Search Android system settings (e.g. set wifi, set battery, set dns)", SECTION_SYSTEM))
        add(CommandSpec("info <app>", "Open system settings page for an app", SECTION_SYSTEM))
        add(CommandSpec("hide <app>", "Hide app from launcher search results", SECTION_SYSTEM))
        add(CommandSpec("unhide <app>", "Restore hidden app back to search results", SECTION_SYSTEM))
        add(CommandSpec("hidden", "View and manage all hidden applications", SECTION_SYSTEM))
        add(CommandSpec("<math>", "Inline calculator, Enter copies the result (e.g. 24 * 7, 2^8)", SECTION_SYSTEM))
        providers.forEach { provider ->
            add(CommandSpec("${provider.keyword} <query>", provider.description, SECTION_SEARCH))
        }
        add(CommandSpec("dl [link]", "Download link, or bare dl downloads the copied link/text (YTDLnis / NewPipe / Cobalt)", SECTION_SEARCH))
        add(CommandSpec("timer <duration>", "Set countdown timer (e.g. timer 20m, timer 45s)", SECTION_SEARCH))
        add(CommandSpec("<scheme>://...", "Execute any custom app deep link URI", SECTION_SEARCH))
    }

    /** Every keyword that suppresses auto-launch while it is being typed. */
    val allKeywords: List<String> = buildList {
        addAll(listOf("pref", "conf", "set", "help", "?", "hidden", "info", "hide", "unhide", "dl", "timer"))
        addAll(providers.map { it.keyword })
    }
}
