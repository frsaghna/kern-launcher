package com.kern.launcher.data.repository

import com.kern.launcher.data.room.dao.LegacyNoteDao
import com.kern.launcher.data.room.entity.LegacyNoteEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Read/export access to notes preserved by the v4 -> v5 migration. */
class LegacyNotesRepository(private val dao: LegacyNoteDao) {

    fun observeCount(): Flow<Int> = dao.observeCount()

    suspend fun exportText(): String = formatExport(dao.getAll())

    companion object {
        fun formatExport(notes: List<LegacyNoteEntity>): String {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
            val builder = StringBuilder()
            builder.appendLine("Kern legacy notes export")
            builder.appendLine("${notes.size} note(s) preserved from Kern 1.0.3")
            builder.appendLine()
            notes.forEach { note ->
                val flags = buildList {
                    if (note.isPinned) add("pinned")
                    if (note.isStarred) add("starred")
                    if (note.isCompleted) add("completed")
                    note.reminderAt?.let { add("reminder ${dateFormat.format(Date(it))}") }
                }
                builder.appendLine("--- ${dateFormat.format(Date(note.createdAt))}" + if (flags.isEmpty()) "" else " (${flags.joinToString(", ")})")
                builder.appendLine(note.content)
                builder.appendLine()
            }
            return builder.toString().trimEnd() + "\n"
        }
    }
}
