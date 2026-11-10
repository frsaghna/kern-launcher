package com.kern.launcher

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.kern.launcher.ui.ViewModelFactory
import com.kern.launcher.ui.home.HomeScreen
import com.kern.launcher.ui.home.HomeViewModel
import com.kern.launcher.ui.notes.NoteViewModel
import com.kern.launcher.ui.settings.SettingsScreen
import com.kern.launcher.ui.settings.SettingsViewModel
import com.kern.launcher.ui.theme.KernTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

enum class Screen {
    HOME,
    SETTINGS
}

class MainActivity : ComponentActivity() {

    private val factory by lazy { ViewModelFactory(applicationContext) }
    private val homeViewModel: HomeViewModel by viewModels { factory }
    private val settingsViewModel: SettingsViewModel by viewModels { factory }
    private val noteViewModel: NoteViewModel by viewModels { factory }

    private val targetPageIndex = MutableStateFlow<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        handleIncomingIntent(intent)

        setContent {
            val userSettings by homeViewModel.userSettings.collectAsState()
            val query by homeViewModel.query.collectAsState()
            val targetPage by targetPageIndex.collectAsState()

            KernTheme(userSettings = userSettings) {
                var currentScreen by remember { mutableStateOf(Screen.HOME) }

                val backHandlerEnabled = currentScreen == Screen.SETTINGS || (currentScreen == Screen.HOME && query.isNotEmpty())
                BackHandler(enabled = backHandlerEnabled) {
                    if (currentScreen == Screen.SETTINGS) {
                        currentScreen = Screen.HOME
                    } else if (query.isNotEmpty()) {
                        homeViewModel.onQueryChange("")
                    }
                }

                when (currentScreen) {
                    Screen.HOME -> {
                        HomeScreen(
                            viewModel = homeViewModel,
                            noteViewModel = noteViewModel,
                            onOpenSettings = { currentScreen = Screen.SETTINGS },
                            targetPage = targetPage,
                            onPageHandled = { targetPageIndex.value = null }
                        )
                    }
                    Screen.SETTINGS -> {
                        SettingsScreen(
                            viewModel = settingsViewModel,
                            onBack = { currentScreen = Screen.HOME }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return

        val action = intent.action
        val openNotesExtra = intent.getBooleanExtra("open_notes", false)

        if (openNotesExtra) {
            targetPageIndex.value = 1
            return
        }

        // Shared text from another app (e.g. WhatsApp, Chrome, Reddit, Twitter)
        if (action == Intent.ACTION_SEND && (intent.type == "text/plain" || intent.type?.startsWith("text/") == true)) {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)
                ?: intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
            if (!text.isNullOrBlank()) {
                lifecycleScope.launch {
                    factory.noteRepository.addNote(content = text.trim())
                    Toast.makeText(applicationContext, "Saved to Notes", Toast.LENGTH_SHORT).show()
                }
                targetPageIndex.value = 1
            }
        }
        // Google Assistant / Gemini voice action or Android 14+ Note app action
        else if (action == "com.google.android.gms.actions.CREATE_NOTE" || action == "android.intent.action.CREATE_NOTE") {
            val text = intent.getStringExtra(Intent.EXTRA_TEXT)
                ?: intent.getStringExtra("com.google.android.gms.actions.extra.TEXT")
                ?: intent.getStringExtra(Intent.EXTRA_SUBJECT)
                ?: ""
            if (text.isNotBlank()) {
                lifecycleScope.launch {
                    factory.noteRepository.addNote(content = text.trim())
                    Toast.makeText(applicationContext, "Note saved: $text", Toast.LENGTH_SHORT).show()
                }
            }
            targetPageIndex.value = 1
        }
    }
}
