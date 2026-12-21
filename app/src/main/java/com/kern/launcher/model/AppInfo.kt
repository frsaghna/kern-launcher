package com.kern.launcher.model

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    /** Precomputed at index time so ranking never lowercases per keystroke. */
    val lowercaseLabel: String = label.lowercase(),
    val versionCode: Long = 0L,
    val usageCount: Int = 0,
    val lastUsedTime: Long = 0L
)
