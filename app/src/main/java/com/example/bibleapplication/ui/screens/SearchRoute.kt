package com.example.bibleapplication.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import com.example.bibleapplication.BibleApplication
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.ui.search.ParsedReference
import com.example.bibleapplication.ui.viewmodel.SearchViewModel

@Composable
fun SearchRoute(
    backStackEntry: NavBackStackEntry,
    onBackClick: () -> Unit,
    onResultClick: (SearchResult) -> Unit,
    onReferenceClick: (ParsedReference) -> Unit,
    onBookClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val application = LocalContext.current.applicationContext as BibleApplication
    val searchViewModel: SearchViewModel = viewModel(
        viewModelStoreOwner = backStackEntry,
        factory = application.appContainer.searchViewModelFactory,
        extras = backStackEntry.defaultViewModelCreationExtras
    )
    val query by searchViewModel.query.collectAsStateWithLifecycle()
    val state by searchViewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    SearchScreen(
        query = query,
        state = state,
        focusRequester = focusRequester,
        onQueryChange = searchViewModel::onQueryChanged,
        onSearch = { keyboardController?.hide() },
        onBackClick = onBackClick,
        onRetry = searchViewModel::retry,
        onResultClick = onResultClick,
        onReferenceClick = onReferenceClick,
        onBookClick = onBookClick,
        modifier = modifier
    )
}
