package com.example.bibleapplication.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import com.example.bibleapplication.BibleApplication
import com.example.bibleapplication.ui.components.ReadingFeedbackContent
import com.example.bibleapplication.ui.state.ChaptersUiState
import com.example.bibleapplication.ui.state.ReadingUiState
import com.example.bibleapplication.ui.viewmodel.ChaptersViewModel

@Composable
fun ChaptersRoute(
    backStackEntry: NavBackStackEntry,
    onBackClick: () -> Unit,
    onChapterClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val application = LocalContext.current.applicationContext as BibleApplication
    val chaptersViewModel: ChaptersViewModel = viewModel(
        viewModelStoreOwner = backStackEntry,
        factory = application.appContainer.chaptersViewModelFactory,
        extras = backStackEntry.defaultViewModelCreationExtras
    )
    val currentState = chaptersViewModel.uiState.collectAsStateWithLifecycle().value

    when (currentState) {
        ChaptersUiState.Loading -> ReadingFeedbackContent(
            state = ReadingUiState.Loading,
            onRetry = {},
            modifier = modifier
        )
        is ChaptersUiState.Error -> ReadingFeedbackContent(
            state = ReadingUiState.Error(currentState.messageResId),
            onRetry = chaptersViewModel::loadBook,
            modifier = modifier
        )
        is ChaptersUiState.Success -> ChaptersScreen(
            bookName = currentState.bookName,
            chapterCount = currentState.chapterCount,
            onBackClick = onBackClick,
            onChapterClick = onChapterClick,
            modifier = modifier
        )
    }
}
