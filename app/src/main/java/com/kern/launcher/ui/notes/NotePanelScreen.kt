@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.kern.launcher.ui.notes

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kern.launcher.data.room.entity.NoteEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun NotePanelScreen(
    viewModel: NoteViewModel,
    sharpCorners: Boolean,
    isTransparentBg: Boolean = false,
    isActivePage: Boolean = true,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val notes by viewModel.notes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var inputText by remember { mutableStateOf("") }
    var pendingReminderAt by remember { mutableStateOf<Long?>(null) }
    var isSearchVisible by remember { mutableStateOf(false) }
    var filterStarredOnly by remember { mutableStateOf(false) }
    val searchFocusRequester = remember { FocusRequester() }
    val composerFocusRequester = remember { FocusRequester() }

    val displayedNotes = remember(notes, filterStarredOnly) {
        if (filterStarredOnly) notes.filter { it.isStarred } else notes
    }

    // Auto-focus composer when swiping into Notes
    LaunchedEffect(isActivePage) {
        if (isActivePage && !isSearchVisible) {
            delay(120)
            try {
                composerFocusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Exception) {}
        }
    }

    // Re-focus composer when screen unlocks while in Notes
    DisposableEffect(lifecycleOwner, isActivePage) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME && isActivePage && !isSearchVisible) {
                coroutineScope.launch {
                    delay(120)
                    try {
                        composerFocusRequester.requestFocus()
                        keyboardController?.show()
                    } catch (_: Exception) {}
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(isSearchVisible) {
        if (isSearchVisible) {
            try {
                searchFocusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Exception) {}
        } else if (isActivePage) {
            try {
                composerFocusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Exception) {}
        }
    }

    // Dialog state for long-pressing a note
    var selectedNoteForOptions by remember { mutableStateOf<NoteEntity?>(null) }
    var showReminderPickerForNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showReminderPresetDialog by remember { mutableStateOf(false) }

    // Scroll to bottom when new note is added
    LaunchedEffect(displayedNotes.size) {
        if (displayedNotes.isNotEmpty()) {
            listState.animateScrollToItem(displayedNotes.size - 1)
        }
    }

    val cornerRadius = if (sharpCorners) 0.dp else 12.dp
    val bubbleCornerRadius = if (sharpCorners) 0.dp else 16.dp

    val onSendNote = {
        if (inputText.isNotBlank()) {
            val textToSend = inputText.trim()
            viewModel.addNote(content = textToSend, reminderAt = pendingReminderAt)
            inputText = ""
            pendingReminderAt = null
        }
    }

    // When search is open or filtered by starred, Back key handles them first
    BackHandler(enabled = isSearchVisible || filterStarredOnly) {
        if (isSearchVisible) {
            viewModel.onSearchQueryChange("")
            isSearchVisible = false
        } else if (filterStarredOnly) {
            filterStarredOnly = false
        }
    }

    val containerBg = if (isTransparentBg) Color.Transparent else MaterialTheme.colorScheme.background

    Surface(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        color = containerBg
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header (clean passthrough without top gradient scrim)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                if (!isSearchVisible) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = if (filterStarredOnly) "STARRED" else "NOTES",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                color = if (filterStarredOnly) Color(0xFFFFC107) else MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = if (filterStarredOnly) {
                                if (displayedNotes.isEmpty()) "No starred notes"
                                else "${displayedNotes.size} starred"
                            } else {
                                if (notes.isEmpty()) "Empty" else "${notes.size} note${if (notes.size > 1) "s" else ""}"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                fontSize = 11.sp
                            )
                        )
                    }

                    // Star filter toggle button (WhatsApp style)
                    IconButton(onClick = { filterStarredOnly = !filterStarredOnly }) {
                        Icon(
                            imageVector = if (filterStarredOnly) Icons.Default.Star else Icons.Outlined.StarOutline,
                            contentDescription = "Starred Notes",
                            tint = if (filterStarredOnly) Color(0xFFFFC107) else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                        )
                    }

                    IconButton(onClick = { isSearchVisible = true }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Notes",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                        )
                    }
                } else {
                    // Inline search bar
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(cornerRadius))
                            .background(
                                if (isTransparentBg) MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                RoundedCornerShape(cornerRadius)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.onSearchQueryChange(it) },
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(searchFocusRequester),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            decorationBox = { innerTextField ->
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search notes...",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        )

                        IconButton(
                            onClick = {
                                viewModel.onSearchQueryChange("")
                                isSearchVisible = false
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close search",
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Sticky Pinned Message Banner (Always at top even when scrolling)
            val pinnedNote = notes.firstOrNull { it.isPinned }
            AnimatedVisibility(
                visible = pinnedNote != null && !filterStarredOnly,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                pinnedNote?.let { pinned ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(cornerRadius))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(cornerRadius)
                            )
                            .clickable {
                                val targetIndex = displayedNotes.indexOfFirst { it.id == pinned.id }
                                if (targetIndex >= 0) {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(targetIndex)
                                    }
                                }
                            },
                        color = if (isTransparentBg) MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                else MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned note",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PINNED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                        fontSize = 9.sp
                                    )
                                )
                                Text(
                                    text = pinned.content.replace('\n', ' '),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { viewModel.togglePinned(pinned) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Unpin",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Chat Message Stream
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                if (displayedNotes.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Text(
                                text = if (filterStarredOnly) "⭐" else "💬",
                                fontSize = 36.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (filterStarredOnly) {
                                    "No starred notes"
                                } else if (searchQuery.isNotBlank()) {
                                    "No notes found matching \"$searchQuery\""
                                } else {
                                    "Notes to yourself"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (filterStarredOnly) {
                                    "Tap and hold any message and select Star."
                                } else if (searchQuery.isNotBlank()) {
                                    "Try searching something else"
                                } else {
                                    "Type a message below to jot down thoughts, links, or reminders."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(displayedNotes, key = { it.id }) { note ->
                            NoteBubble(
                                note = note,
                                cornerRadius = bubbleCornerRadius,
                                isTransparentBg = isTransparentBg,
                                onLongClick = { selectedNoteForOptions = note },
                                onClick = { selectedNoteForOptions = note },
                                onReminderClick = { showReminderPickerForNote = note }
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }

            // Bottom Area (Pending Reminder indicator + Composer) with subtle gradient backdrop
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isTransparentBg) {
                            Modifier.background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Black.copy(alpha = 0.55f)
                                    )
                                )
                            )
                        } else Modifier
                    )
            ) {
                // Pending Reminder indicator above composer
                AnimatedVisibility(
                    visible = pendingReminderAt != null,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    pendingReminderAt?.let { remTime ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(cornerRadius))
                                .background(
                                    if (isTransparentBg) MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                )
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    RoundedCornerShape(cornerRadius)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reminder: ${formatReminderTime(remTime)}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { pendingReminderAt = null },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove reminder",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Chat Composer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reminder Trigger Button
                    IconButton(
                        onClick = { showReminderPresetDialog = true },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (pendingReminderAt != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                else if (isTransparentBg) MaterialTheme.colorScheme.surface.copy(alpha = 0.70f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                1.dp,
                                if (pendingReminderAt != null) MaterialTheme.colorScheme.primary
                                else if (isTransparentBg) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = if (pendingReminderAt != null) Icons.Default.NotificationsActive else Icons.Default.AccessTime,
                            contentDescription = "Set Reminder",
                            tint = if (pendingReminderAt != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Text Input Box
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(cornerRadius))
                            .background(
                                if (isTransparentBg) MaterialTheme.colorScheme.surface.copy(alpha = 0.70f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                1.dp,
                                if (isTransparentBg) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                RoundedCornerShape(cornerRadius)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(composerFocusRequester),
                            maxLines = 5,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            decorationBox = { innerTextField ->
                                if (inputText.isEmpty()) {
                                    Text(
                                        text = "Type a note to self...",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Send Button
                    IconButton(
                        onClick = { onSendNote() },
                        enabled = inputText.isNotBlank(),
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                if (inputText.isNotBlank()) MaterialTheme.colorScheme.primary
                                else if (isTransparentBg) MaterialTheme.colorScheme.surface.copy(alpha = 0.70f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                1.dp,
                                if (inputText.isNotBlank()) MaterialTheme.colorScheme.primary
                                else if (isTransparentBg) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Save Note",
                            tint = if (inputText.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    // Contextual options dialog on note
    selectedNoteForOptions?.let { note ->
        AlertDialog(
            onDismissRequest = { selectedNoteForOptions = null },
            title = {
                Text(
                    text = "NOTE OPTIONS",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = note.content,
                        maxLines = 3,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Option: Pin / Unpin
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(cornerRadius))
                            .combinedClickable {
                                viewModel.togglePinned(note)
                                selectedNoteForOptions = null
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (note.isPinned) Icons.Outlined.PushPin else Icons.Filled.PushPin,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (note.isPinned) "Unpin Message" else "Pin to Top",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Option: Star / Unstar (WhatsApp style)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(cornerRadius))
                            .combinedClickable {
                                viewModel.toggleStarred(note)
                                selectedNoteForOptions = null
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (note.isStarred) Icons.Outlined.StarOutline else Icons.Default.Star,
                            contentDescription = null,
                            tint = if (note.isStarred) MaterialTheme.colorScheme.onSurface else Color(0xFFFFC107),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (note.isStarred) "Unstar Message" else "Star Message",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Option: Set / Edit Reminder
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(cornerRadius))
                            .combinedClickable {
                                showReminderPickerForNote = note
                                selectedNoteForOptions = null
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (note.reminderAt != null) "Change / Remove Reminder" else "Set Reminder",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Option: Copy
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(cornerRadius))
                            .combinedClickable {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Kern Note", note.content)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Note copied to clipboard", Toast.LENGTH_SHORT).show()
                                selectedNoteForOptions = null
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "Copy text", style = MaterialTheme.typography.bodyMedium)
                    }

                    // Option: Delete
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(cornerRadius))
                            .combinedClickable {
                                viewModel.deleteNote(note)
                                selectedNoteForOptions = null
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Delete Note",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.error)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedNoteForOptions = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Reminder preset dialog for upcoming new note
    if (showReminderPresetDialog) {
        ReminderPresetsDialog(
            context = context,
            onReminderSelected = { timestamp ->
                pendingReminderAt = timestamp
                showReminderPresetDialog = false
            },
            onDismiss = { showReminderPresetDialog = false }
        )
    }

    // Reminder preset dialog for existing note
    showReminderPickerForNote?.let { note ->
        ReminderPresetsDialog(
            context = context,
            currentReminder = note.reminderAt,
            onReminderSelected = { timestamp ->
                viewModel.updateReminder(note, timestamp)
                showReminderPickerForNote = null
            },
            onRemoveReminder = {
                viewModel.updateReminder(note, null)
                showReminderPickerForNote = null
            },
            onDismiss = { showReminderPickerForNote = null }
        )
    }
}

@Composable
fun NoteBubble(
    note: NoteEntity,
    cornerRadius: androidx.compose.ui.unit.Dp,
    isTransparentBg: Boolean = false,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
    onReminderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPinned = note.isPinned
    val hasReminder = note.reminderAt != null

    val bubbleBg = if (isTransparentBg) {
        if (isPinned) MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        else MaterialTheme.colorScheme.surface.copy(alpha = 0.68f)
    } else {
        if (isPinned) MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
        else MaterialTheme.colorScheme.surface
    }

    val bubbleBorderColor = if (isPinned) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
    } else {
        if (isTransparentBg) MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            modifier = Modifier
                .widthIn(min = 80.dp, max = 310.dp)
                .clip(RoundedCornerShape(cornerRadius))
                .border(
                    width = if (isPinned) 1.5.dp else 1.dp,
                    color = bubbleBorderColor,
                    shape = RoundedCornerShape(cornerRadius)
                )
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                ),
            color = bubbleBg
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                // Pin label if pinned
                if (isPinned) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pinned",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "PINNED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                }

                // Note Body Text
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Bottom Meta: Reminder badge + Created timestamp
                // Align to End without fillMaxWidth() to allow natural auto-sizing!
                Row(
                    modifier = Modifier.align(Alignment.End),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (note.reminderAt != null) {
                        val isOverdue = note.reminderAt < System.currentTimeMillis()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (isOverdue) MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                )
                                .border(
                                    0.5.dp,
                                    if (isOverdue) MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                    RoundedCornerShape(4.dp)
                                )
                                .combinedClickable { onReminderClick() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = formatReminderTime(note.reminderAt),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    // Starred indicator (WhatsApp style)
                    if (note.isStarred) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Starred",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(12.dp)
                        )
                    }

                    // Created Time
                    Text(
                        text = formatNoteTime(note.createdAt),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun ReminderPresetsDialog(
    context: Context,
    currentReminder: Long? = null,
    onReminderSelected: (Long) -> Unit,
    onRemoveReminder: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val presets = remember {
        val now = System.currentTimeMillis()
        val calTomorrow = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val calTonight = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        listOf(
            "In 15 minutes" to (now + 15 * 60 * 1000L),
            "In 1 hour" to (now + 60 * 60 * 1000L),
            "In 3 hours" to (now + 3 * 60 * 60 * 1000L),
            "Tonight at 20:00" to calTonight.timeInMillis,
            "Tomorrow at 09:00" to calTomorrow.timeInMillis
        )
    }

    val launchCustomPicker = {
        val nowCal = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val chosenCal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, dayOfMonth)
                }
                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        chosenCal.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        chosenCal.set(Calendar.MINUTE, minute)
                        chosenCal.set(Calendar.SECOND, 0)
                        if (chosenCal.timeInMillis > System.currentTimeMillis()) {
                            onReminderSelected(chosenCal.timeInMillis)
                        } else {
                            Toast.makeText(context, "Please choose a time in the future", Toast.LENGTH_SHORT).show()
                        }
                    },
                    nowCal.get(Calendar.HOUR_OF_DAY),
                    nowCal.get(Calendar.MINUTE),
                    true
                ).show()
            },
            nowCal.get(Calendar.YEAR),
            nowCal.get(Calendar.MONTH),
            nowCal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "SET REMINDER",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                presets.forEach { (label, timestamp) ->
                    TextButton(
                        onClick = { onReminderSelected(timestamp) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = formatReminderTime(timestamp),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 11.sp
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Custom date/time picker
                TextButton(
                    onClick = {
                        onDismiss()
                        launchCustomPicker()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Pick custom date & time...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                if (currentReminder != null && onRemoveReminder != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = onRemoveReminder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Remove reminder",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.error
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun formatNoteTime(timestamp: Long): String {
    val noteDate = Calendar.getInstance().apply { timeInMillis = timestamp }
    val today = Calendar.getInstance()

    return if (noteDate.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
        noteDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    ) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    } else if (noteDate.get(Calendar.YEAR) == today.get(Calendar.YEAR)) {
        SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(timestamp))
    } else {
        SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(timestamp))
    }
}

private fun formatReminderTime(timestamp: Long): String {
    val remDate = Calendar.getInstance().apply { timeInMillis = timestamp }
    val today = Calendar.getInstance()
    val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }

    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))

    return when {
        remDate.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
        remDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> {
            "Today $timeStr"
        }
        remDate.get(Calendar.YEAR) == tomorrow.get(Calendar.YEAR) &&
        remDate.get(Calendar.DAY_OF_YEAR) == tomorrow.get(Calendar.DAY_OF_YEAR) -> {
            "Tomorrow $timeStr"
        }
        remDate.get(Calendar.YEAR) == today.get(Calendar.YEAR) -> {
            SimpleDateFormat("d MMM HH:mm", Locale.getDefault()).format(Date(timestamp))
        }
        else -> {
            SimpleDateFormat("d MMM yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))
        }
    }
}
