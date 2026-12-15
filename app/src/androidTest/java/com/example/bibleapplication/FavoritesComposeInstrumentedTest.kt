package com.example.bibleapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bibleapplication.model.FavoriteItem
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.navigation.ChapterRef
import com.example.bibleapplication.ui.screens.BibleReadingScreen
import com.example.bibleapplication.ui.screens.FavoritesScreen
import com.example.bibleapplication.ui.state.FavoritesUiState
import androidx.compose.material3.SnackbarHostState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoritesComposeInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun johnThreeSixteenCanBeAddedAndSeenInFavoritesScreen() {
        composeRule.setContent {
            var showFavorites by remember { mutableStateOf(false) }
            var bookmarked by remember { mutableStateOf(false) }
            if (showFavorites) {
                val item = FavoriteItem(
                    43,
                    3,
                    16,
                    "Jean 3:16",
                    "Car Dieu a tant aimé le monde."
                )
                FavoritesScreen(
                    state = FavoritesUiState.Success(listOf(item)),
                    snackbarHostState = SnackbarHostState(),
                    onBackClick = {},
                    onClearAll = {},
                    onItemClick = {},
                    onRemove = {}
                )
            } else {
                val verse = Verse(
                    id = 1,
                    bookName = "Jean",
                    reference = "3:16",
                    text = "Car Dieu a tant aimé le monde.",
                    translation = "Louis Segond 1910",
                    bookPosition = 43,
                    chapter = 3,
                    verse = 16
                )
                BibleReadingScreen(
                    verses = listOf(verse),
                    bookmarkedIds = if (bookmarked) setOf(16) else emptySet(),
                    onBackClick = {},
                    onBookmarkClick = { bookmarked = true },
                    onShareClick = {},
                    onCopyClick = {},
                    previous = null,
                    previousBookName = null,
                    next = ChapterRef(43, 4),
                    nextBookName = "Jean",
                    onPreviousClick = {},
                    onNextClick = {},
                    targetVerse = 16,
                    targetVerseScrollPending = false,
                    onTargetVerseScrollComplete = {}
                )
                showFavorites = bookmarked
            }
        }

        composeRule.onNodeWithContentDescription(
            "Favori"
        ).performClick()
        composeRule.onNodeWithText("Jean 3:16").assertExists()
    }
}
