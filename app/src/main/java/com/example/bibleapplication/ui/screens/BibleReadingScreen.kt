package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.bibleapplication.ui.components.BibleTopBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.CompositionLocalProvider
import com.example.bibleapplication.R
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.model.sampleVerses
import com.example.bibleapplication.ui.components.VerseCard
import com.example.bibleapplication.ui.molecules.ChapterNavigationBar
import com.example.bibleapplication.ui.navigation.ChapterRef
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleReadingScreen(
    verses: List<Verse>,
    bookmarkedIds: Set<Int>,
    onBackClick: () -> Unit,
    onBookmarkClick: (Verse) -> Unit,
    onShareClick: (Verse) -> Unit,
    onCopyClick: (Verse) -> Unit,
    previous: ChapterRef?,
    previousBookName: String?,
    next: ChapterRef?,
    nextBookName: String?,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    targetVerse: Int? = null,
    targetVerseScrollPending: Boolean = false,
    onTargetVerseScrollComplete: () -> Unit = {},
    textScale: Float = 1.0f,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    var displayedChapter by rememberSaveable { mutableStateOf<String?>(null) }
    val chapterKey = "${verses.firstOrNull()?.bookName}:${verses.firstOrNull()?.reference?.substringBefore(':')}"
    LaunchedEffect(chapterKey, verses, targetVerse, targetVerseScrollPending) {
        val chapterChanged = displayedChapter != chapterKey
        if (chapterChanged) displayedChapter = chapterKey
        if (targetVerseScrollPending) {
            val targetIndex = targetVerse?.let { verseNumber ->
                verses.indexOfFirst { it.reference.substringAfter(':').toIntOrNull() == verseNumber }
            } ?: -1
            if (targetIndex >= 0) listState.scrollToItem(targetIndex)
            onTargetVerseScrollComplete()
        } else if (chapterChanged) {
            listState.scrollToItem(0)
        }
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BibleTopBar(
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
        },
        bottomBar = {
            ChapterNavigationBar(
                previous = previous,
                previousBookName = previousBookName,
                next = next,
                nextBookName = nextBookName,
                onPreviousClick = onPreviousClick,
                onNextClick = onNextClick
            )
        }
    ) { innerPadding ->
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = LocalDensity.current.density,
                fontScale = LocalDensity.current.fontScale * textScale
            )
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(verses, key = { verse -> verse.id }) { verse ->
                VerseCard(
                    verse = verse,
                    isBookmarked = verse.verse in bookmarkedIds,
                    highlighted = targetVerse == verse.reference.substringAfter(':').toIntOrNull(),
                    onBookmarkClick = { onBookmarkClick(verse) },
                    onShareClick = { onShareClick(verse) },
                    onCopyClick = { onCopyClick(verse) }
                )
            }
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
            onBackClick = {},
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {},
            previous = null,
            previousBookName = null,
            next = ChapterRef(1, 2),
            nextBookName = "Genèse",
            onPreviousClick = {},
            onNextClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun BibleReadingScreenLargeTextPreview() {
    val verses = LocalContext.current.sampleVerses()
    BibleapplicationTheme {
        BibleReadingScreen(
            verses = verses,
            bookmarkedIds = emptySet(),
            onBackClick = {},
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {},
            previous = null,
            previousBookName = null,
            next = ChapterRef(1, 2),
            nextBookName = "Genèse",
            onPreviousClick = {},
            onNextClick = {},
            textScale = 1.5f
        )
    }
}
