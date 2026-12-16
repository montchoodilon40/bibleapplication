package com.example.bibleapplication

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.room.Room
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bibleapplication.data.settings.ReadingMode
import com.example.bibleapplication.data.repository.UserDataRepository
import com.example.bibleapplication.data.repository.UserDataRepositoryImpl
import com.example.bibleapplication.data.user.UserDatabase
import com.example.bibleapplication.model.FavoriteItem
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.navigation.ChapterRef
import com.example.bibleapplication.ui.screens.BibleReadingScreen
import com.example.bibleapplication.ui.screens.FavoritesScreen
import com.example.bibleapplication.ui.screens.SearchScreen
import com.example.bibleapplication.ui.search.ParsedReference
import com.example.bibleapplication.ui.state.FavoritesUiState
import com.example.bibleapplication.ui.state.SearchUiState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReadingSelectionInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun longPressSelectsVersesAndSystemBackClosesSelection() {
        composeRule.setContent { SelectionTestHost() }
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val oneSelected = context.resources.getQuantityString(R.plurals.selected_verses_count, 1, 1)
        val twoSelected = context.resources.getQuantityString(R.plurals.selected_verses_count, 2, 2)

        composeRule.onNodeWithTag("continuous-verse-16")
            .performTouchInput { longClick() }
        composeRule.onNodeWithText(oneSelected).assertExists()

        composeRule.onNodeWithTag("continuous-verse-17")
            .performTouchInput { longClick() }
        composeRule.onNodeWithText(twoSelected).assertExists()

        Espresso.pressBack()

        composeRule.onNodeWithText(twoSelected).assertDoesNotExist()
        composeRule.onNodeWithText(
            context.getString(
                R.string.reading_title_format,
                context.getString(R.string.verse_jhn_3_16_book),
                "3"
            )
        )
            .assertExists()
    }

    @Test
    fun groupedFavoriteIsVisibleInFavoritesScreen() = runBlocking {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val database = Room.inMemoryDatabaseBuilder(context, UserDatabase::class.java).build()
        val repository = UserDataRepositoryImpl(database.bookmarkDao(), database.historyDao())
        try {
            composeRule.setContent { SelectionTestHost(userDataRepository = repository) }

            composeRule.onNodeWithTag("continuous-verse-16")
                .performTouchInput { longClick() }
            composeRule.onNodeWithTag("continuous-verse-17")
                .performTouchInput { longClick() }
            composeRule.onNodeWithContentDescription(context.getString(R.string.action_favorite))
                .performClick()

            val reference16 = context.getString(
                    R.string.search_result_reference_format,
                    context.getString(R.string.verse_jhn_3_16_book),
                    3,
                    16
                )
            val reference17 = context.getString(
                    R.string.search_result_reference_format,
                    context.getString(R.string.verse_jhn_3_16_book),
                    3,
                    17
                )
            composeRule.waitUntil(5_000) {
                composeRule.onAllNodesWithText(reference16).fetchSemanticsNodes().isNotEmpty() &&
                    composeRule.onAllNodesWithText(reference17).fetchSemanticsNodes().isNotEmpty()
            }
        } finally {
            database.close()
        }
    }

    @Test
    fun openingSearchResultHighlightsItsVerseInContinuousMode() {
        composeRule.setContent { SearchTargetTestHost() }
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()

        composeRule.onNodeWithText(
            context.getString(
                R.string.search_result_reference_format,
                context.getString(R.string.verse_jhn_3_16_book),
                3,
                16
            )
        ).performClick()

        composeRule.onNodeWithTag("continuous-highlighted-verse-16").assertExists()
    }
}

@Composable
private fun SelectionTestHost(
    startWithSearch: Boolean = false,
    userDataRepository: UserDataRepository? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bookName = stringResource(R.string.verse_jhn_3_16_book)
    val verse16Text = stringResource(R.string.verse_jhn_3_16_text)
    val verse17Text = stringResource(R.string.continuous_preview_verse_17)
    val translation = stringResource(R.string.translation_lsg_1910)
    val verses = remember(bookName, verse16Text, verse17Text, translation) {
        listOf(
            Verse(316, bookName, "3:16", verse16Text, translation, 43, 3, 16),
            Verse(317, bookName, "3:17", verse17Text, translation, 43, 3, 17)
        )
    }
    var selected by remember { mutableStateOf(emptySet<Int>()) }
    var bookmarked by remember { mutableStateOf(emptySet<Int>()) }
    val databaseBookmarks = userDataRepository
        ?.observeBookmarks()
        ?.collectAsState(initial = emptyList())
        ?.value
        .orEmpty()
    var showingFavorites by remember { mutableStateOf(false) }
    var targetVerse by remember { mutableStateOf<Int?>(null) }
    var showingSearch by remember { mutableStateOf(startWithSearch) }

    if (showingFavorites) {
        val bookmarkedNumbers = if (userDataRepository == null) {
            bookmarked
        } else {
            databaseBookmarks.map { it.verse }.toSet()
        }
        val items = bookmarkedNumbers.sorted().map { number ->
            FavoriteItem(
                bookPosition = 43,
                chapter = 3,
                verse = number,
                reference = context.getString(
                    R.string.search_result_reference_format,
                    bookName,
                    3,
                    number
                ),
                text = if (number == 16) verse16Text else verse17Text
            )
        }
        FavoritesScreen(
            state = FavoritesUiState.Success(items),
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {},
            onClearAll = {},
            onItemClick = {},
            onRemove = {}
        )
    } else if (showingSearch) {
        SearchScreen(
            query = stringResource(R.string.continuous_search_query),
            state = SearchUiState.Results(
                items = listOf(
                    SearchResult(316, "JHN", bookName, 43, 3, 16, verse16Text)
                ),
                total = 1,
                truncated = false,
                reference = ParsedReference("JHN", bookName, 43, 3, 16)
            ),
            focusRequester = remember { FocusRequester() },
            onQueryChange = {},
            onSearch = {},
            onBackClick = {},
            onRetry = {},
            onResultClick = { result ->
                targetVerse = result.verse
                showingSearch = false
            },
            onReferenceClick = {}
        )
    } else {
        BibleReadingScreen(
            verses = verses,
            bookmarkedIds = bookmarked,
            onBackClick = {},
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {},
            previous = ChapterRef(43, 2),
            previousBookName = bookName,
            next = ChapterRef(43, 4),
            nextBookName = bookName,
            onPreviousClick = {},
            onNextClick = {},
            targetVerse = targetVerse,
            targetVerseScrollPending = targetVerse != null,
            onTargetVerseScrollComplete = {},
            readingMode = ReadingMode.CONTINUOUS,
            selectedVerseNumbers = selected,
            onVerseLongPress = { selected = selected + it.verse },
            onVerseToggle = {
                selected = if (it.verse in selected) selected - it.verse else selected + it.verse
            },
            onClearSelection = { selected = emptySet() },
            onToggleSelectedBookmarks = {
                if (userDataRepository != null) {
                    scope.launch {
                        userDataRepository.toggleBookmarks(43, 3, selected)
                    }
                } else {
                    bookmarked = if (selected.all { it in bookmarked }) {
                        bookmarked - selected
                    } else {
                        bookmarked + selected
                    }
                }
                showingFavorites = true
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun SearchTargetTestHost() {
    SelectionTestHost(startWithSearch = true)
}
