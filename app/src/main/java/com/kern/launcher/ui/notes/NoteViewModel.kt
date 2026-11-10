package com.kern.launcher.ui.notes

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kern.launcher.data.repository.NoteRepository
import com.kern.launcher.data.room.entity.NoteEntity
import com.kern.launcher.service.reminder.NoteReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class NoteViewModel(
    private val noteRepository: NoteRepository,
    private val context: Context
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val notes: StateFlow<List<NoteEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                noteRepository.getAllNotes()
            } else {
                noteRepository.searchNotes(query.trim())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun addNote(content: String, reminderAt: Long? = null) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val id = noteRepository.addNote(content = content.trim(), reminderAt = reminderAt)
            if (reminderAt != null && reminderAt > System.currentTimeMillis()) {
                NoteReminderScheduler.scheduleReminder(
                    context = context,
                    noteId = id,
                    content = content.trim(),
                    triggerAtMillis = reminderAt
                )
            }
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            if (note.reminderAt != null) {
                NoteReminderScheduler.cancelReminder(context, note.id)
            }
            noteRepository.deleteNote(note.id)
        }
    }

    fun togglePinned(note: NoteEntity) {
        viewModelScope.launch {
            noteRepository.togglePinned(note.id)
        }
    }

    fun toggleStarred(note: NoteEntity) {
        viewModelScope.launch {
            noteRepository.toggleStarred(note.id)
        }
    }

    fun toggleCompleted(note: NoteEntity) {
        viewModelScope.launch {
            noteRepository.toggleCompleted(note.id)
        }
    }

    fun updateReminder(note: NoteEntity, reminderAt: Long?) {
        viewModelScope.launch {
            if (reminderAt != null && reminderAt > System.currentTimeMillis()) {
                NoteReminderScheduler.scheduleReminder(
                    context = context,
                    noteId = note.id,
                    content = note.content,
                    triggerAtMillis = reminderAt
                )
            } else {
                NoteReminderScheduler.cancelReminder(context, note.id)
            }
            noteRepository.updateReminder(note.id, reminderAt)
        }
    }
}
