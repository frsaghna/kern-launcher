package com.kern.launcher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.kern.launcher.model.UserSettings
import com.kern.launcher.ui.components.ClockView
import com.kern.launcher.ui.components.CommandBar
import com.kern.launcher.ui.components.DateView
import com.kern.launcher.ui.components.DownloadDialog
import com.kern.launcher.ui.components.HelpDialog
import com.kern.launcher.ui.components.HiddenAppsDialog
import com.kern.launcher.ui.notes.NotePanelScreen
import com.kern.launcher.ui.notes.NoteViewModel
import com.kern.launcher.ui.search.SearchResultList
import com.kern.launcher.ui.tui.TuiHomeScreen
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    noteViewModel: NoteViewModel,
    onOpenSettings: () -> Unit,
    targetPage: Int? = null,
    onPageHandled: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()
    val userSettings by viewModel.userSettings.collectAsState()
    val query by viewModel.query.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(targetPage) {
        if (targetPage != null) {
            pagerState.animateScrollToPage(targetPage)
            onPageHandled()
        }
    }

    BackHandler(enabled = pagerState.currentPage == 1) {
        coroutineScope.launch {
            pagerState.animateScrollToPage(0)
        }
    }

    val isHomeActive = pagerState.currentPage == 0
    val isNotesActive = pagerState.currentPage == 1

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
        userScrollEnabled = true
    ) { page ->
        when (page) {
            0 -> {
                if (userSettings.tuiViewMode) {
                    TuiHomeScreen(
                        viewModel = viewModel,
                        onOpenSettings = onOpenSettings,
                        isActivePage = isHomeActive,
                        onNavigateToNotes = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(1)
                            }
                        }
                    )
                } else {
                    HomeStandardContent(
                        viewModel = viewModel,
                        userSettings = userSettings,
                        query = query,
                        isActivePage = isHomeActive,
                        onOpenSettings = onOpenSettings
                    )
                }
            }
            1 -> {
                NotePanelScreen(
                    viewModel = noteViewModel,
                    sharpCorners = userSettings.sharpCorners,
                    isTransparentBg = userSettings.isTransparentBg,
                    isActivePage = isNotesActive,
                    onBack = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(0)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeStandardContent(
    viewModel: HomeViewModel,
    userSettings: UserSettings,
    query: String,
    onOpenSettings: () -> Unit,
    isActivePage: Boolean = true,
    modifier: Modifier = Modifier
) {
    val searchResults by viewModel.searchResults.collectAsState()
    val selectedIndex by viewModel.selectedIndex.collectAsState()
    val hiddenApps by viewModel.hiddenApps.collectAsState()
    val context = LocalContext.current

    var showHelpDialog by remember { mutableStateOf(false) }
    var showHiddenAppsDialog by remember { mutableStateOf(false) }
    var downloadTargetUrl by remember { mutableStateOf<String?>(null) }

    if (showHelpDialog) {
        HelpDialog(
            sharpCorners = userSettings.sharpCorners,
            onDismiss = { showHelpDialog = false }
        )
    }

    if (showHiddenAppsDialog) {
        HiddenAppsDialog(
            hiddenApps = hiddenApps,
            onUnhideApp = { pkg -> viewModel.unhideApp(pkg) },
            sharpCorners = userSettings.sharpCorners,
            onDismiss = { showHiddenAppsDialog = false }
        )
    }

    downloadTargetUrl?.let { targetUrl ->
        DownloadDialog(
            initialUrl = targetUrl,
            sharpCorners = userSettings.sharpCorners,
            onDismiss = { downloadTargetUrl = null }
        )
    }

    val containerBg = if (userSettings.isTransparentBg) Color.Transparent else MaterialTheme.colorScheme.background

    val clockColumnAlign = when (userSettings.clockAlignment.uppercase()) {
        "CENTER" -> Alignment.CenterHorizontally
        "RIGHT" -> Alignment.End
        else -> Alignment.Start
    }

    val gestureModifier = if (userSettings.swipeRightPackage.isNotBlank()) {
        Modifier.pointerInput(userSettings.swipeRightPackage) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var change = down
                var totalX = 0f
                var totalY = 0f
                val edgeInsetPx = 36.dp.toPx()
                val isEdgeTouch = down.position.x < edgeInsetPx || down.position.x > (size.width - edgeInsetPx)

                while (change.pressed) {
                    val event = awaitPointerEvent()
                    val current = event.changes.firstOrNull() ?: break
                    val delta = current.position - current.previousPosition
                    totalX += delta.x
                    totalY += delta.y
                    change = current
                }

                if (!isEdgeTouch && totalX > 150f && totalX > kotlin.math.abs(totalY) * 2.5f) {
                    val intent = context.packageManager.getLaunchIntentForPackage(userSettings.swipeRightPackage)
                    if (intent != null) context.startActivity(intent)
                }
            }
        }
    } else {
        Modifier
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = containerBg
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .then(gestureModifier)
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(top = 2.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // Clock & Date Section
                if (userSettings.showClock) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = clockColumnAlign
                    ) {
                        ClockView(
                            is24Hour = userSettings.clockFormat24h,
                            fontSizeOption = userSettings.clockFontSize,
                            alignmentOption = userSettings.clockAlignment
                        )

                        if (userSettings.showDate) {
                            Spacer(modifier = Modifier.height(4.dp))
                            DateView(alignmentOption = userSettings.clockAlignment)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Command Bar
                CommandBar(
                    query = query,
                    onQueryChange = { viewModel.onQueryChange(it) },
                    onExecute = {
                        viewModel.executeCurrentSelection(
                            onOpenSettings = onOpenSettings,
                            onOpenHelp = { showHelpDialog = true },
                            onOpenHiddenApps = { showHiddenAppsDialog = true },
                            onOpenDownloader = { url -> downloadTargetUrl = url }
                        )
                    },
                    onNavigateHistoryUp = { viewModel.navigateHistoryUp() },
                    onNavigateHistoryDown = { viewModel.navigateHistoryDown() },
                    onOpenSettings = onOpenSettings,
                    autoFocus = userSettings.autoFocusKeyboard,
                    sharpCorners = userSettings.sharpCorners,
                    isTransparentBg = userSettings.isTransparentBg,
                    isActivePage = isActivePage
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Search Results Dropdown List
                AnimatedVisibility(
                    visible = searchResults.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    SearchResultList(
                        results = searchResults,
                        selectedIndex = selectedIndex,
                        showAppIcons = userSettings.showAppIcons,
                        sharpCorners = userSettings.sharpCorners,
                        alignmentOption = userSettings.appListAlignment,
                        fontSizeOption = userSettings.appListFontSize,
                        showOutlines = userSettings.showAppListOutlines,
                        onResultSelected = { result ->
                            viewModel.executeResult(
                                result = result,
                                onOpenSettings = onOpenSettings,
                                onOpenHelp = { showHelpDialog = true },
                                onOpenHiddenApps = { showHiddenAppsDialog = true },
                                onOpenDownloader = { url -> downloadTargetUrl = url }
                            )
                        }
                    )
                }
            }
        }
    }
}
