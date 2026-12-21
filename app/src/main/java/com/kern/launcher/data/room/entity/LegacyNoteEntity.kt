package com.kern.launcher.data.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Notes preserved from Kern <= 1.0.3 by MIGRATION_4_5. The notes feature is
 * gone in v5; these rows exist only so the user can export them from
 * Settings ("Export legacy notes"). Nothing writes new rows.
 */
@Entity(tableName = "legacy_notes")
data class LegacyNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val reminderAt: Long? = null,
    val isPinned: Boolean = false,
    val isStarred: Boolean = false,
    val isCompleted: Boolean = false
)
