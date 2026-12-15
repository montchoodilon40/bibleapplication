package com.example.bibleapplication.ui.viewmodel

import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.FakeUserDataRepository
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.state.HistoryUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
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
class HistoryViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun historyIsSortedAndCanBeRemovedOrCleared() = runTest {
        val userRepository = FakeUserDataRepository()
        userRepository.recordChapterOpened(1, 1)
        kotlinx.coroutines.delay(2)
        userRepository.recordChapterOpened(43, 3)
        val viewModel = HistoryViewModel(
            FakeBibleRepository(),
            userRepository,
            kotlinx.coroutines.Dispatchers.Unconfined
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value as HistoryUiState.Success
        assertEquals("Jean", state.items.first().bookName)

        viewModel.remove(state.items.first())
        advanceUntilIdle()
        assertEquals(1, (viewModel.uiState.value as HistoryUiState.Success).items.size)

        viewModel.clearAll()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is HistoryUiState.Empty)
    }

    private class FakeBibleRepository : BibleRepository {
        override fun getBooks(): Flow<List<BookEntity>> = flowOf(
            listOf(
                BookEntity("GEN", "Genèse", "AT", 1, 50),
                BookEntity("JHN", "Jean", "NT", 43, 21)
            )
        )
        override fun getBooksByTestament(testament: String): Flow<List<BookEntity>> = getBooks()
        override suspend fun getBook(bookPosition: Int): BookEntity? =
            if (bookPosition == 1) BookEntity("GEN", "Genèse", "AT", 1, 50)
            else if (bookPosition == 43) BookEntity("JHN", "Jean", "NT", 43, 21)
            else null
        override suspend fun getChapterCountsByPosition(): Map<Int, Int> =
            mapOf(1 to 50, 43 to 21)
        override suspend fun getChapterCount(bookId: String): Int? = null
        override fun getVersesByChapter(bookId: String, chapter: Int): Flow<List<Verse>> =
            flowOf(emptyList())
        override fun searchVerses(ftsQuery: String, limit: Int): Flow<List<SearchResult>> =
            flowOf(emptyList())
        override suspend fun countSearch(ftsQuery: String): Int = 0
        override suspend fun getVerse(bookId: String, chapter: Int, verse: Int): Verse? = null
        override suspend fun getVerseByPosition(
            bookPosition: Int,
            chapter: Int,
            verse: Int
        ): Verse? = null
    }

    class MainDispatcherRule : TestWatcher() {
        override fun starting(description: Description) {
            Dispatchers.setMain(StandardTestDispatcher())
        }
        override fun finished(description: Description) {
            Dispatchers.resetMain()
        }
    }
}
