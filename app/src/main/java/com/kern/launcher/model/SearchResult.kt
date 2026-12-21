package com.kern.launcher.model

enum class SearchResultType {
    APP,
    BUILTIN_COMMAND,
    CALCULATOR_RESULT,
    HISTORY
}

data class SearchResult(
    val id: String,
    val type: SearchResultType,
    val title: String,
    val subtitle: String,
    /** Set for app rows; the icon itself loads lazily in the row. */
    val iconPackage: String? = null,
    val iconVersionCode: Long = 0L,
    val actionCommand: Command,
    val score: Double = 0.0
)
