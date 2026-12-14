package com.example.bibleapplication.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibleapplication.BibleApplication
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.components.ReadingFeedbackContent
import com.example.bibleapplication.ui.state.ReadingUiState
import com.example.bibleapplication.ui.viewmodel.ReadingViewModel

@Composable
fun ReadingRoute(
    onShareClick: (Verse) -> Unit,
    onCopyClick: (Verse) -> Unit,
    modifier: Modifier = Modifier
) {
    val application = LocalContext.current.applicationContext as BibleApplication
    val readingViewModel: ReadingViewModel = viewModel(
        factory = application.appContainer.readingViewModelFactory
    )
    val uiState = readingViewModel.uiState.collectAsStateWithLifecycle().value
    val bookmarkedIds = readingViewModel.bookmarkedIds.collectAsStateWithLifecycle().value

    when (uiState) {
        ReadingUiState.Loading,
        is ReadingUiState.Error -> ReadingFeedbackContent(
            state = uiState,
            onRetry = { readingViewModel.loadChapter(DEFAULT_BOOK_ID, DEFAULT_CHAPTER) },
            modifier = modifier
        )
        is ReadingUiState.Success -> BibleReadingScreen(
            verses = uiState.verses,
            bookmarkedIds = bookmarkedIds,
            onBookmarkClick = { verse -> readingViewModel.toggleBookmark(verse.id) },
            onShareClick = onShareClick,
            onCopyClick = onCopyClick,
            modifier = modifier
        )
    }
}

private const val DEFAULT_BOOK_ID = 1
private const val DEFAULT_CHAPTER = 1
