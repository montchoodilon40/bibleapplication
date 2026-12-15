package com.example.bibleapplication.ui.viewmodel

import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.FakeUserDataRepository
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.state.FavoritesUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadsSortedFavoritesAndIgnoresMissingVerse() = runTest {
        val userRepository = FakeUserDataRepository()
        userRepository.addBookmark(43, 3, 16)
        userRepository.addBookmark(66, 22, 99)
        val viewModel = FavoritesViewModel(
            FakeBibleRepository(),
            userRepository,
            kotlinx.coroutines.Dispatchers.Unconfined
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value as FavoritesUiState.Success
        assertEquals(1, state.items.size)
        assertEquals("Jean 3:16", state.items.single().reference)
    }

    @Test
    fun removeRestoreAndClearFavorites() = runTest {
        val userRepository = FakeUserDataRepository()
        userRepository.addBookmark(43, 3, 16)
        val viewModel = FavoritesViewModel(
            FakeBibleRepository(),
            userRepository,
            kotlinx.coroutines.Dispatchers.Unconfined
        )
        advanceUntilIdle()
        val item = (viewModel.uiState.value as FavoritesUiState.Success).items.single()

        viewModel.remove(item)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is FavoritesUiState.Empty)

        viewModel.restore(item)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is FavoritesUiState.Success)

        viewModel.clearAll()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is FavoritesUiState.Empty)
    }

    private class FakeBibleRepository : BibleRepository {
        override fun getBooks(): Flow<List<BookEntity>> =
            flowOf(listOf(BookEntity("JHN", "Jean", "NT", 43, 21)))
        override fun getBooksByTestament(testament: String): Flow<List<BookEntity>> = getBooks()
        override suspend fun getBook(bookPosition: Int): BookEntity? =
            if (bookPosition == 43) {
                BookEntity("JHN", "Jean", "NT", 43, 21)
            } else null
        override suspend fun getChapterCountsByPosition(): Map<Int, Int> = mapOf(43 to 21)
        override suspend fun getChapterCount(bookId: String): Int? = 21
        override fun getVersesByChapter(bookId: String, chapter: Int): Flow<List<Verse>> =
            flowOf(emptyList())
        override fun searchVerses(ftsQuery: String, limit: Int): Flow<List<SearchResult>> =
            flowOf(emptyList())
        override suspend fun countSearch(ftsQuery: String): Int = 0
        override suspend fun getVerse(bookId: String, chapter: Int, verse: Int): Verse? =
            getVerseByPosition(43, chapter, verse)
        override suspend fun getVerseByPosition(
            bookPosition: Int,
            chapter: Int,
            verse: Int
        ): Verse? =
            if (bookPosition == 43 && chapter == 3 && verse == 16) {
                Verse(
                    id = 1,
                    bookName = "Jean",
                    reference = "3:16",
                    text = "Texte du verset",
                    translation = "Louis Segond 1910",
                    bookPosition = 43,
                    chapter = 3,
                    verse = 16
                )
            } else null
    }

    class MainDispatcherRule(
        private val dispatcher: TestDispatcher = StandardTestDispatcher()
    ) : TestWatcher() {
        override fun starting(description: Description) =
            Dispatchers.setMain(dispatcher)
        override fun finished(description: Description) =
            Dispatchers.resetMain()
    }
}
