package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import com.example.bibleapplication.ui.components.BibleTopBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BibleTopBar(
                title = { Text(text = stringResource(R.string.app_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back)
                        )
                    }
                },
                actions = {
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
            onSearchClick = {},
            onBackClick = {}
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
            onSearchClick = {},
            onBackClick = {}
        )
    }
}
