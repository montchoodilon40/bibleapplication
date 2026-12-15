package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.bibleapplication.R
import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.state.SearchUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun debouncesInputAndStoresQueryInSavedStateHandle() = runTest {
        val repository = FakeBibleRepository()
        val handle = SavedStateHandle()
        val viewModel = SearchViewModel(handle, repository)

        viewModel.onQueryChanged("Fils unique")
        assertEquals(SearchUiState.Loading, viewModel.uiState.value)
        advanceTimeBy(299)
        runCurrent()
        assertTrue(repository.queries.isEmpty())

        advanceTimeBy(1)
        advanceUntilIdle()
        assertEquals("Fils unique", handle["searchQuery"])
        assertEquals(1, repository.queries.size)
        assertTrue(viewModel.uiState.value is SearchUiState.Results)
    }

    @Test
    fun shortInputReturnsIdleWithoutQueryingRepository() = runTest {
        val repository = FakeBibleRepository()
        val viewModel = SearchViewModel(SavedStateHandle(), repository)
        viewModel.onQueryChanged("valid")
        advanceTimeBy(300)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value is SearchUiState.Results)
        val queryCount = repository.queries.size

        viewModel.onQueryChanged("a")
        assertEquals(SearchUiState.Idle, viewModel.uiState.value)

        advanceTimeBy(300)
        advanceUntilIdle()

        assertEquals(SearchUiState.Idle, viewModel.uiState.value)
        assertEquals(queryCount, repository.queries.size)
    }

    @Test
    fun newUsefulQueryImmediatelyReplacesEmptyWithLoading() = runTest {
        val repository = FakeBibleRepository(empty = true)
        val viewModel = SearchViewModel(SavedStateHandle(), repository)
        viewModel.onQueryChanged("vide")
        advanceTimeBy(300)
        advanceUntilIdle()
        assertEquals(SearchUiState.Empty, viewModel.uiState.value)

        viewModel.onQueryChanged("nouveau")
        assertEquals(SearchUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun latestQueryCancelsObsoleteSearch() = runTest {
        val repository = FakeBibleRepository(searchDelayMillis = 500)
        val viewModel = SearchViewModel(SavedStateHandle(), repository)
        viewModel.onQueryChanged("ancien")
        advanceTimeBy(300)
        runCurrent()
        viewModel.onQueryChanged("nouveau")
        advanceTimeBy(300)
        runCurrent()
        advanceUntilIdle()

        assertEquals(listOf("ancien*", "nouveau*"), repository.queries)
        assertEquals(2, (viewModel.uiState.value as SearchUiState.Results).items.single().id)
    }

    @Test
    fun emptyAndErrorStatesAreReported() = runTest {
        val emptyViewModel = SearchViewModel(SavedStateHandle(), FakeBibleRepository(empty = true))
        emptyViewModel.onQueryChanged("vide")
        advanceTimeBy(300)
        advanceUntilIdle()
        assertEquals(SearchUiState.Empty, emptyViewModel.uiState.value)

        val errorViewModel = SearchViewModel(SavedStateHandle(), FakeBibleRepository(fail = true))
        errorViewModel.onQueryChanged("erreur")
        advanceTimeBy(300)
        advanceUntilIdle()
        assertEquals(
            SearchUiState.Error(R.string.search_error_message),
            errorViewModel.uiState.value
        )
    }

    @Test
    fun validReferenceAloneHasNoEmptyTextResultState() = runTest {
        val viewModel = SearchViewModel(
            SavedStateHandle(),
            FakeBibleRepository(empty = true)
        )
        viewModel.onQueryChanged("jean 3:16")
        advanceTimeBy(300)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value is SearchUiState.ReferenceOnly)
    }

    private class FakeBibleRepository(
        private val empty: Boolean = false,
        private val fail: Boolean = false,
        private val searchDelayMillis: Long = 0
    ) : BibleRepository {
        val queries = mutableListOf<String>()

        override fun getBooks(): Flow<List<BookEntity>> = flowOf(
            listOf(BookEntity("JHN", "Jean", "NT", 43, 21))
        )
        override fun getBooksByTestament(testament: String): Flow<List<BookEntity>> =
            flowOf(emptyList())
        override suspend fun getBook(bookPosition: Int): BookEntity? = null
        override suspend fun getChapterCountsByPosition(): Map<Int, Int> = emptyMap()
        override suspend fun getChapterCount(bookId: String): Int? = null
        override fun getVersesByChapter(bookId: String, chapter: Int): Flow<List<Verse>> =
            flowOf(emptyList())
        override fun searchVerses(ftsQuery: String, limit: Int): Flow<List<SearchResult>> =
            flow {
                queries += ftsQuery
                if (fail) error("Search failure")
                delay(searchDelayMillis)
                emit(
                    if (empty) emptyList()
                    else listOf(
                        SearchResult(
                            id = if (ftsQuery.contains("nouveau")) 2 else 1,
                            bookId = "GEN",
                            bookName = "Genèse",
                            bookPosition = 1,
                            chapter = 1,
                            verse = 1,
                            text = "test"
                        )
                    )
                )
            }
        override suspend fun countSearch(ftsQuery: String): Int =
            if (empty) 0 else 1
        override suspend fun getVerse(bookId: String, chapter: Int, verse: Int): Verse? =
            if (bookId == "JHN" && chapter == 3 && verse == 16) {
                Verse(1, "Jean", "3:16", "Texte", "Louis Segond 1910", 43, 3, 16)
            } else null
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
