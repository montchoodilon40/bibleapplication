package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.History
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.R
import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.ui.components.BookList
import com.example.bibleapplication.ui.molecules.TestamentSelector
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksScreen(
    books: List<BookEntity>,
    selectedTestament: Int,
    onTestamentSelected: (Int) -> Unit,
    onBookClick: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onFavoritesClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = stringResource(R.string.books_title)) },
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = stringResource(R.string.open_favorites)
                        )
                    }
                    IconButton(onClick = onHistoryClick) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = stringResource(R.string.open_history)
                        )
                    }
                    IconButton(onClick = onSearchClick) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.open_search)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TestamentSelector(
                selectedIndex = selectedTestament,
                onSelectionChanged = onTestamentSelected
            )
            BookList(
                books = books,
                onBookClick = onBookClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BooksScreenOldTestamentPreview() {
    BibleapplicationTheme {
        BooksScreen(
            books = listOf(BookEntity("GEN", "Genèse", "AT", 1, 50)),
            selectedTestament = 0,
            onTestamentSelected = {},
            onBookClick = {},
            onSearchClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BooksScreenNewTestamentPreview() {
    BibleapplicationTheme {
        BooksScreen(
            books = listOf(BookEntity("MAT", "Matthieu", "NT", 40, 28)),
            selectedTestament = 1,
            onTestamentSelected = {},
            onBookClick = {},
            onSearchClick = {}
        )
    }
}
