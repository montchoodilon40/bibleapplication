package com.example.bibleapplication.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.ui.atoms.SearchResultItem
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun SearchResultsList(
    results: List<SearchResult>,
    query: String,
    onResultClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(results, key = SearchResult::id) { result ->
            SearchResultItem(
                result = result,
                query = query,
                onClick = onResultClick
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchResultsListPreview() {
    BibleapplicationTheme {
        SearchResultsList(
            results = listOf(
                SearchResult(1, "JHN", "Jean", 43, 3, 16, "Fils unique")
            ),
            query = "Fils unique",
            onResultClick = {}
        )
    }
}
