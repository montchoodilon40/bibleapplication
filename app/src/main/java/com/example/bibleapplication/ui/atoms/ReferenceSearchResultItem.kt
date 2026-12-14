package com.example.bibleapplication.ui.atoms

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
import com.example.bibleapplication.ui.search.ParsedReference
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun ReferenceSearchResultItem(
    reference: ParsedReference,
    onClick: (ParsedReference) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        onClick = { onClick(reference) },
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = if (reference.verse == null) {
                stringResource(
                    R.string.search_open_chapter_format,
                    reference.bookName,
                    reference.chapter
                )
            } else {
                stringResource(
                    R.string.search_open_verse_format,
                    reference.bookName,
                    reference.chapter,
                    reference.verse
                )
            },
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ReferenceSearchResultItemPreview() {
    BibleapplicationTheme {
        ReferenceSearchResultItem(
            reference = ParsedReference("JHN", "Jean", 43, 3, 16),
            onClick = {}
        )
    }
}
