package com.kern.launcher.data.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Persisted app index so search works instantly after a reboot. */
@Entity(tableName = "app_index")
data class AppIndexEntity(
    @PrimaryKey val packageName: String,
    val activityName: String,
    val label: String,
    val lowercaseLabel: String,
    val versionCode: Long = 0L,
    val lastUpdateTime: Long = 0L,
    val updatedAt: Long = 0L
)
