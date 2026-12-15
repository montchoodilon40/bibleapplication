package com.example.bibleapplication.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibleapplication.BibleApplication
import com.example.bibleapplication.ui.components.ReadingFeedbackContent
import com.example.bibleapplication.ui.state.BooksUiState
import com.example.bibleapplication.ui.state.ReadingUiState
import com.example.bibleapplication.ui.viewmodel.BooksViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.BackHandler
import com.example.bibleapplication.ui.components.BibleDrawerContent
import com.example.bibleapplication.ui.navigation.DrawerDestination
import kotlinx.coroutines.launch

@Composable
fun BooksRoute(
    onBookClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onFavoritesClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onMenuDestinationClick: (DrawerDestination) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val application = LocalContext.current.applicationContext as BibleApplication
    val booksViewModel: BooksViewModel = viewModel(
        factory = application.appContainer.booksViewModelFactory
    )
    val uiState by booksViewModel.uiState.collectAsStateWithLifecycle()
    var selectedTestament by rememberSaveable { mutableIntStateOf(0) }

    val currentState = uiState
    when (currentState) {
        BooksUiState.Loading -> ReadingFeedbackContent(
            state = ReadingUiState.Loading,
            onRetry = {},
            modifier = modifier
        )
        is BooksUiState.Error -> ReadingFeedbackContent(
            state = ReadingUiState.Error(currentState.messageResId),
            onRetry = booksViewModel::loadBooks,
            modifier = modifier
        )
        is BooksUiState.Success -> {
            val drawerState = rememberDrawerState(DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            BackHandler(enabled = drawerState.isOpen) {
                scope.launch { drawerState.close() }
            }
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    androidx.compose.material3.ModalDrawerSheet {
                        BibleDrawerContent(
                            active = DrawerDestination.Books,
                            onDestinationClick = { destination ->
                                scope.launch {
                                    drawerState.close()
                                    onMenuDestinationClick(destination)
                                }
                            }
                        )
                    }
                }
            ) {
                BooksScreen(
                    books = if (selectedTestament == OLD_TESTAMENT_INDEX) {
                        currentState.oldTestament
                    } else {
                        currentState.newTestament
                    },
                    selectedTestament = selectedTestament,
                    onTestamentSelected = { selectedTestament = it },
                    onBookClick = onBookClick,
                    onSearchClick = onSearchClick,
                    onFavoritesClick = onFavoritesClick,
                    onHistoryClick = onHistoryClick,
                    onMenuClick = { scope.launch { drawerState.open() } },
                    modifier = modifier
                )
            }
        }
    }
}

private const val OLD_TESTAMENT_INDEX = 0
