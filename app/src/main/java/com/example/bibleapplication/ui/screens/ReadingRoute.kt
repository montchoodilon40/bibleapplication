package com.example.bibleapplication.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import com.example.bibleapplication.BibleApplication
import com.example.bibleapplication.R
import com.example.bibleapplication.data.settings.ReadingMode
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.components.ReadingFeedbackContent
import com.example.bibleapplication.ui.state.ReadingUiState
import com.example.bibleapplication.ui.viewmodel.ReadingViewModel

@Composable
fun ReadingRoute(
    backStackEntry: NavBackStackEntry,
    onBackClick: () -> Unit,
    onShareClick: (Verse) -> Unit,
    onCopyClick: (Verse) -> Unit,
    textScale: Float = 1.0f,
    modifier: Modifier = Modifier,
    readingMode: ReadingMode = ReadingMode.CARDS,
    onShareTextClick: (String) -> Unit = {},
    onCopyTextClick: (String) -> Unit = {}
) {
    val application = LocalContext.current.applicationContext as BibleApplication
    val readingViewModel: ReadingViewModel = viewModel(
        viewModelStoreOwner = backStackEntry,
        factory = application.appContainer.readingViewModelFactory,
        extras = backStackEntry.defaultViewModelCreationExtras
    )
    val uiState = readingViewModel.uiState.collectAsStateWithLifecycle().value
    val bookmarkedIds = readingViewModel.bookmarkedIds.collectAsStateWithLifecycle().value
    val selectedVerseNumbers =
        readingViewModel.selectedVerseNumbers.collectAsStateWithLifecycle().value
    val referenceFormat = LocalContext.current.getString(R.string.verse_share_reference_format)

    DisposableEffect(readingViewModel) {
        onDispose { readingViewModel.onScreenExit() }
    }

    when (uiState) {
        ReadingUiState.Loading,
        is ReadingUiState.Error -> ReadingFeedbackContent(
            state = uiState,
            onRetry = readingViewModel::reloadChapter,
            modifier = modifier
        )
        is ReadingUiState.Success -> BibleReadingScreen(
            verses = uiState.verses,
            bookmarkedIds = bookmarkedIds,
            onBackClick = onBackClick,
            onBookmarkClick = { verse -> readingViewModel.toggleBookmark(verse.id) },
            onShareClick = onShareClick,
            onCopyClick = onCopyClick,
            previous = uiState.previous,
            previousBookName = uiState.previousBookName,
            next = uiState.next,
            nextBookName = uiState.nextBookName,
            onPreviousClick = readingViewModel::onPreviousClick,
            onNextClick = readingViewModel::onNextClick,
            targetVerse = uiState.targetVerse,
            targetVerseScrollPending = uiState.targetVerseScrollPending,
            onTargetVerseScrollComplete = readingViewModel::onTargetVerseScrollComplete,
            textScale = textScale,
            modifier = modifier,
            readingMode = readingMode,
            selectedVerseNumbers = selectedVerseNumbers,
            onVerseLongPress = readingViewModel::onVerseLongPress,
            onVerseToggle = readingViewModel::onVerseToggle,
            onClearSelection = readingViewModel::clearSelection,
            onToggleSelectedBookmarks = readingViewModel::toggleSelectedBookmarks,
            onCopySelected = {
                readingViewModel.buildSelectedShareText(referenceFormat)?.let(onCopyTextClick)
            },
            onShareSelected = {
                readingViewModel.buildSelectedShareText(referenceFormat)?.let(onShareTextClick)
            }
        )
    }
}
