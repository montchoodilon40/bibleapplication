package com.example.bibleapplication.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.ui.atoms.BookListItem
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun BookList(
    books: List<BookEntity>,
    onBookClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(books, key = BookEntity::position) { book ->
            BookListItem(
                name = book.name,
                chapterCount = book.chapterCount,
                onClick = { onBookClick(book.position) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BookListPreview() {
    BibleapplicationTheme {
        BookList(
            books = listOf(
                BookEntity("GEN", "Genèse", "AT", 1, 50),
                BookEntity("EXO", "Exode", "AT", 2, 40)
            ),
            onBookClick = {}
        )
    }
}
