package com.example.bibleapplication.ui.atoms

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.ui.search.SearchTextHighlighter
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun SearchResultItem(
    result: SearchResult,
    query: String,
    onClick: (SearchResult) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        onClick = { onClick(result) },
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(
                    R.string.search_result_reference_format,
                    result.bookName,
                    result.chapter,
                    result.verse
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = SearchTextHighlighter.highlight(result.text, query),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchResultItemPreview() {
    BibleapplicationTheme {
        SearchResultItem(
            result = SearchResult(
                id = 1,
                bookId = "JHN",
                bookName = "Jean",
                bookPosition = 43,
                chapter = 3,
                verse = 16,
                text = "Car Dieu a tant aimé le monde qu'il a donné son Fils unique."
            ),
            query = "Fils unique",
            onClick = {}
        )
    }
}
