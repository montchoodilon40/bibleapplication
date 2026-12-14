package com.example.bibleapplication.ui.atoms

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.R

@Composable
fun BookTitleText(book: String, modifier: Modifier = Modifier) {
    Text(
        text = book,
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Preview(showBackground = true)
@Composable
private fun BookTitleTextPreview() {
    BookTitleText(book = stringResource(R.string.verse_jer_7_7_book))
}
