package com.kern.launcher.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.kern.launcher.data.datastore.SettingsDataStore
import com.kern.launcher.data.repository.AppRepository
import com.kern.launcher.data.repository.CommandHistoryRepository
import com.kern.launcher.data.repository.HiddenAppRepository
import com.kern.launcher.data.repository.NoteRepository
import com.kern.launcher.data.room.AppDatabase
import com.kern.launcher.ui.home.HomeViewModel
import com.kern.launcher.ui.notes.NoteViewModel
import com.kern.launcher.ui.settings.SettingsViewModel

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {

    private val db = AppDatabase.getInstance(context)
    val appRepository = AppRepository(context, db.appUsageDao())
    val historyRepository = CommandHistoryRepository(db.commandHistoryDao())
    val hiddenAppRepository = HiddenAppRepository(db.hiddenAppDao())
    val noteRepository = NoteRepository(db.noteDao())
    val settingsDataStore = SettingsDataStore(context)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                HomeViewModel(appRepository, historyRepository, hiddenAppRepository, settingsDataStore, context) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                SettingsViewModel(settingsDataStore, historyRepository, hiddenAppRepository, appRepository) as T
            }
            modelClass.isAssignableFrom(NoteViewModel::class.java) -> {
                NoteViewModel(noteRepository, context) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
