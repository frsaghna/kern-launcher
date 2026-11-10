package com.kern.launcher.data.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val reminderAt: Long? = null,
    val isPinned: Boolean = false,
    val isStarred: Boolean = false,
    val isCompleted: Boolean = false
)
