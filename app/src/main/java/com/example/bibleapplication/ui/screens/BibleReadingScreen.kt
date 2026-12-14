package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.model.sampleVerses
import com.example.bibleapplication.ui.components.VerseCard
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleReadingScreen(
    verses: List<Verse>,
    bookmarkedIds: Set<Int>,
    onBookmarkClick: (Verse) -> Unit,
    onShareClick: (Verse) -> Unit,
    onCopyClick: (Verse) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    val firstVerse = verses.firstOrNull()
                    Text(
                        text = if (firstVerse == null) {
                            stringResource(R.string.reading_screen_title)
                        } else {
                            stringResource(
                                R.string.reading_title_format,
                                firstVerse.bookName,
                                firstVerse.reference.substringBefore(':')
                            )
                        }
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(verses, key = { verse -> verse.id }) { verse ->
                VerseCard(
                    verse = verse,
                    isBookmarked = verse.id in bookmarkedIds,
                    onBookmarkClick = { onBookmarkClick(verse) },
                    onShareClick = { onShareClick(verse) },
                    onCopyClick = { onCopyClick(verse) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BibleReadingScreenPreview() {
    val verses = LocalContext.current.sampleVerses()
    BibleapplicationTheme {
        BibleReadingScreen(
            verses = verses,
            bookmarkedIds = emptySet(),
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {}
        )
    }
}
