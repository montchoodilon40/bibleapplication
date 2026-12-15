package com.example.bibleapplication.ui.viewmodel

import com.example.bibleapplication.R
import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.ui.state.BooksUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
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
class BooksViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadingThenSuccessSeparatesOldAndNewTestament() = runTest {
        val repository = FakeBibleRepository()
        val viewModel = BooksViewModel(repository)

        repository.books.emit(REAL_COUNTS_BOOKS)
        advanceUntilIdle()

        val state = viewModel.uiState.value as BooksUiState.Success
        assertEquals(39, state.oldTestament.size)
        assertEquals(27, state.newTestament.size)
    }

    @Test
    fun errorStateWhenRepositoryFails() = runTest {
        val viewModel = BooksViewModel(FakeBibleRepository(fail = true))
        advanceUntilIdle()

        assertEquals(
            BooksUiState.Error(R.string.books_error_message),
            viewModel.uiState.value
        )
    }

    private class FakeBibleRepository(
        private val fail: Boolean = false
    ) : BibleRepository {
        val books = MutableSharedFlow<List<BookEntity>>(replay = 1)

        override fun getBooks(): Flow<List<BookEntity>> =
            if (fail) flow { throw IllegalStateException("Test failure") } else books

        override fun getBooksByTestament(testament: String): Flow<List<BookEntity>> =
            if (fail) flow { throw IllegalStateException("Test failure") } else
                flowOf(REAL_COUNTS_BOOKS.filter { it.testament == testament })

        override suspend fun getBook(bookPosition: Int): BookEntity? =
            REAL_COUNTS_BOOKS.firstOrNull { it.position == bookPosition }

        override suspend fun getChapterCount(bookId: String): Int? =
            REAL_COUNTS_BOOKS.firstOrNull { it.id == bookId }?.chapterCount

        override suspend fun getChapterCountsByPosition(): Map<Int, Int> =
            REAL_COUNTS_BOOKS.associate { it.position to it.chapterCount }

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

    private companion object {
        val REAL_COUNTS_BOOKS = List(66) { index ->
            val position = index + 1
            BookEntity(
                id = "BOOK$position",
                name = "Livre $position",
                testament = if (position <= 39) "AT" else "NT",
                position = position,
                chapterCount = 1
            )
        }
    }
}
