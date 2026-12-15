package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.bibleapplication.R
import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.ui.state.ChaptersUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class ChaptersViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadingThenSuccessReadsPsalmCount() = runTest {
        val viewModel = ChaptersViewModel(
            savedStateHandle = SavedStateHandle(mapOf("bookId" to 19)),
            repository = FakeBibleRepository()
        )
        advanceUntilIdle()

        assertEquals(
            ChaptersUiState.Success(bookName = "Psaumes", chapterCount = 150),
            viewModel.uiState.value
        )
    }

    @Test
    fun errorStateWhenBookIsMissing() = runTest {
        val viewModel = ChaptersViewModel(
            savedStateHandle = SavedStateHandle(mapOf("bookId" to 999)),
            repository = FakeBibleRepository()
        )
        advanceUntilIdle()

        assertEquals(
            ChaptersUiState.Error(R.string.chapters_error_message),
            viewModel.uiState.value
        )
    }

    private class FakeBibleRepository : BibleRepository {
        override fun getBooks(): Flow<List<BookEntity>> = flowOf(
            listOf(BookEntity("PSA", "Psaumes", "AT", 19, 150))
        )

        override fun getBooksByTestament(testament: String): Flow<List<BookEntity>> =
            getBooks()

        override suspend fun getBook(bookPosition: Int): BookEntity? =
            if (bookPosition == 19) BookEntity("PSA", "Psaumes", "AT", 19, 150) else null

        override suspend fun getChapterCount(bookId: String): Int? =
            if (bookId == "PSA") 150 else null

        override suspend fun getChapterCountsByPosition(): Map<Int, Int> =
            mapOf(19 to 150)

        override fun getVersesByChapter(bookId: String, chapter: Int): Flow<List<Verse>> =
            flowOf(emptyList())

        override fun searchVerses(ftsQuery: String, limit: Int): Flow<List<SearchResult>> =
            flowOf(emptyList())

        override suspend fun countSearch(ftsQuery: String): Int = 0

        override suspend fun getVerse(bookId: String, chapter: Int, verse: Int): Verse? = null
        override suspend fun getVerseByPosition(bookPosition: Int, chapter: Int, verse: Int): Verse? = null
    }

    class MainDispatcherRule(
        private val dispatcher: TestDispatcher = StandardTestDispatcher()
    ) : TestWatcher() {
        override fun starting(description: Description) {
            Dispatchers.setMain(dispatcher)
        }

        override fun finished(description: Description) {
            Dispatchers.resetMain()
        }
    }
}
