package com.kern.launcher.data.repository

import com.kern.launcher.data.room.dao.NoteDao
import com.kern.launcher.data.room.entity.NoteEntity
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {

    fun getAllNotes(): Flow<List<NoteEntity>> = noteDao.getAllNotes()

    fun searchNotes(query: String): Flow<List<NoteEntity>> = noteDao.searchNotes(query)

    suspend fun getNoteById(id: Long): NoteEntity? = noteDao.getNoteById(id)

    suspend fun addNote(
        content: String,
        reminderAt: Long? = null,
        isPinned: Boolean = false,
        isStarred: Boolean = false
    ): Long {
        val note = NoteEntity(
            content = content.trim(),
            createdAt = System.currentTimeMillis(),
            reminderAt = reminderAt,
            isPinned = isPinned,
            isStarred = isStarred,
            isCompleted = false
        )
        return noteDao.insertNote(note)
    }

    suspend fun updateNote(note: NoteEntity) {
        noteDao.updateNote(note)
    }

    suspend fun deleteNote(id: Long) {
        noteDao.deleteNoteById(id)
    }

    suspend fun togglePinned(id: Long) {
        val existing = noteDao.getNoteById(id) ?: return
        val newPinned = !existing.isPinned
        if (newPinned) {
            noteDao.unpinAllNotes()
        }
        noteDao.updateNote(existing.copy(isPinned = newPinned))
    }

    suspend fun toggleStarred(id: Long) {
        val existing = noteDao.getNoteById(id) ?: return
        noteDao.updateNote(existing.copy(isStarred = !existing.isStarred))
    }

    suspend fun toggleCompleted(id: Long) {
        val existing = noteDao.getNoteById(id) ?: return
        noteDao.updateNote(existing.copy(isCompleted = !existing.isCompleted))
    }

    suspend fun updateReminder(id: Long, reminderAt: Long?) {
        val existing = noteDao.getNoteById(id) ?: return
        noteDao.updateNote(existing.copy(reminderAt = reminderAt))
    }
}
