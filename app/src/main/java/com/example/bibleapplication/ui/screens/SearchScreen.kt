package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.bibleapplication.ui.components.BibleTopBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.ui.atoms.ReferenceSearchResultItem
import com.example.bibleapplication.ui.components.SearchResultsList
import com.example.bibleapplication.ui.molecules.SearchTextField
import com.example.bibleapplication.ui.search.ParsedReference
import com.example.bibleapplication.ui.state.SearchUiState
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    query: String,
    state: SearchUiState,
    focusRequester: FocusRequester,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onResultClick: (SearchResult) -> Unit,
    onReferenceClick: (ParsedReference) -> Unit,
    onBookClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BibleTopBar(
                title = {
                    SearchTextField(
                        query = query,
                        onQueryChange = onQueryChange,
                        onSearch = onSearch,
                        focusRequester = focusRequester
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state) {
                is SearchUiState.BookOnly -> androidx.compose.material3.Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .align(Alignment.TopStart),
                    onClick = { onBookClick(state.book.position) },
                    color = androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = stringResource(R.string.search_open_book_format, state.book.name),
                        modifier = Modifier.padding(16.dp),
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                is SearchUiState.ReferenceOnly -> ReferenceSearchResultItem(
                    reference = state.reference,
                    onClick = onReferenceClick,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .align(Alignment.TopStart)
                )
                SearchUiState.Idle -> Text(
                    text = stringResource(R.string.search_help),
                    modifier = Modifier.align(Alignment.Center)
                )
                SearchUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
                SearchUiState.Empty -> Text(
                    text = stringResource(R.string.search_empty),
                    modifier = Modifier.align(Alignment.Center)
                )
                is SearchUiState.Error -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = stringResource(state.messageResId))
                    TextButton(onClick = onRetry) {
                        Text(text = stringResource(R.string.retry))
                    }
                }
                is SearchUiState.Results -> Column(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.search_result_count,
                            state.total,
                            state.total
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    if (state.truncated) {
                        Text(
                            text = stringResource(R.string.search_results_limited),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    state.reference?.let { reference ->
                        ReferenceSearchResultItem(
                            reference = reference,
                            onClick = onReferenceClick,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    SearchResultsList(
                        results = state.items,
                        query = query,
                        onResultClick = onResultClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenIdlePreview() = SearchScreenPreview(SearchUiState.Idle)

@Preview(showBackground = true)
@Composable
private fun SearchScreenLoadingPreview() = SearchScreenPreview(SearchUiState.Loading)

@Preview(showBackground = true)
@Composable
private fun SearchScreenResultsPreview() = SearchScreenPreview(
    SearchUiState.Results(
        items = listOf(SearchResult(1, "JHN", "Jean", 43, 3, 16, "Fils unique")),
        total = 250,
        truncated = true,
        reference = ParsedReference("JHN", "Jean", 43, 3, 16)
    )
)

@Preview(showBackground = true)
@Composable
private fun SearchScreenEmptyPreview() = SearchScreenPreview(SearchUiState.Empty)

@Preview(showBackground = true)
@Composable
private fun SearchScreenReferenceOnlyPreview() = SearchScreenPreview(
    SearchUiState.ReferenceOnly(
        ParsedReference("JHN", "Jean", 43, 3, 16)
    )
)

@Preview(showBackground = true)
@Composable
private fun SearchScreenErrorPreview() = SearchScreenPreview(
    SearchUiState.Error(R.string.search_error_message)
)

@Composable
private fun SearchScreenPreview(state: SearchUiState) {
    BibleapplicationTheme {
        SearchScreen(
            query = "Fils unique",
            state = state,
            focusRequester = FocusRequester(),
            onQueryChange = {},
            onSearch = {},
            onBackClick = {},
            onRetry = {},
            onResultClick = {},
            onReferenceClick = {}
        )
    }
}
