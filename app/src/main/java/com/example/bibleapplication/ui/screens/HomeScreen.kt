package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import com.example.bibleapplication.ui.atoms.relativeTimeText
import com.example.bibleapplication.R
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.components.BibleTopBar
import com.example.bibleapplication.ui.components.VerseCard
import com.example.bibleapplication.ui.state.DailyVerseSection
import com.example.bibleapplication.ui.state.HomeUiState
import com.example.bibleapplication.ui.state.LastReadSection
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun HomeScreen(
    state: HomeUiState,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onDailyVerseClick: (Verse) -> Unit,
    onBookmarkClick: () -> Unit,
    onShareClick: (Verse) -> Unit,
    onCopyClick: (Verse) -> Unit,
    onContinueClick: (Int, Int) -> Unit,
    onStartReadingClick: () -> Unit,
    onBooksClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BibleTopBar(
                title = { Text(stringResource(R.string.app_title)) },
                navigationIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.open_menu))
                    }
                },
                actions = {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Default.Search, contentDescription = stringResource(R.string.open_search))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.daily_verse_title))
            when (val daily = state.dailyVerse) {
                DailyVerseSection.Loading -> CircularProgressIndicator()
                is DailyVerseSection.Error -> Text(stringResource(daily.messageResId))
                is DailyVerseSection.Success -> VerseCard(
                    verse = daily.verse,
                    isBookmarked = daily.isBookmarked,
                    highlighted = false,
                    onBookmarkClick = { onBookmarkClick() },
                    onShareClick = { onShareClick(daily.verse) },
                    onCopyClick = { onCopyClick(daily.verse) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDailyVerseClick(daily.verse) }
                )
            }

            Text(stringResource(R.string.continue_reading_title))
            when (val lastRead = state.lastRead) {
                LastReadSection.Loading -> CircularProgressIndicator()
                LastReadSection.None -> {
                    Text(stringResource(R.string.welcome_title))
                    Button(onClick = onStartReadingClick) {
                        Text(stringResource(R.string.start_reading))
                    }
                }
                is LastReadSection.Success -> {
                    val elapsed = relativeTimeText(lastRead.openedAt)
                    Text("${lastRead.bookName} ${lastRead.chapter}")
                    Text(elapsed)
                    Button(onClick = {
                        onContinueClick(lastRead.bookPosition, lastRead.chapter)
                    }) {
                        Text(stringResource(R.string.continue_reading_action))
                    }
                }
            }

            Text(stringResource(R.string.quick_access_title))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onBooksClick) {
                    Text(stringResource(R.string.quick_books))
                }
                FilledTonalButton(onClick = onSearchClick) {
                    Text(stringResource(R.string.quick_search))
                }
                FilledTonalButton(onClick = onFavoritesClick) {
                    Text(stringResource(R.string.quick_favorites))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenSuccessPreview() {
    BibleapplicationTheme {
        HomeScreen(
            state = HomeUiState(
                DailyVerseSection.Success(
                    Verse(1, "Jean", "3:16", "Car Dieu a tant aimé le monde.", "Louis Segond 1910", 43, 3, 16),
                    false
                ),
                LastReadSection.Success(43, "Jean", 3, System.currentTimeMillis())
            ),
            onMenuClick = {},
            onSearchClick = {},
            onDailyVerseClick = {},
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {},
            onContinueClick = { _, _ -> },
            onStartReadingClick = {},
            onBooksClick = {},
            onFavoritesClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        HomeScreen(
            state = HomeUiState(
                DailyVerseSection.Success(
                    Verse(1, "Jean", "3:16", "Car Dieu a tant aimé le monde.", "Louis Segond 1910", 43, 3, 16),
                    false
                ),
                LastReadSection.Success(43, "Jean", 3, System.currentTimeMillis())
            ),
            onMenuClick = {},
            onSearchClick = {},
            onDailyVerseClick = {},
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {},
            onContinueClick = { _, _ -> },
            onStartReadingClick = {},
            onBooksClick = {},
            onFavoritesClick = {}
        )
    }
}
