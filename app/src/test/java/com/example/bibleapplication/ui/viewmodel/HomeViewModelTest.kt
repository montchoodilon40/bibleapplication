package com.example.bibleapplication.ui.viewmodel

import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.FakeUserDataRepository
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.state.DailyVerseSection
import com.example.bibleapplication.ui.state.LastReadSection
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
class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadsDailyVerseAndLastRead() = runTest {
        val userRepository = FakeUserDataRepository()
        userRepository.recordChapterOpened(43, 3)
        val viewModel = HomeViewModel(
            FakeBibleRepository(),
            userRepository,
            clock = { 1_700_000_000_000L },
            ioDispatcher = Dispatchers.Main
        )
        viewModel.refresh()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.dailyVerse is DailyVerseSection.Success)
        val lastRead = viewModel.uiState.value.lastRead
        assertTrue(lastRead is LastReadSection.Success)
        assertEquals("Jean", (lastRead as LastReadSection.Success).bookName)
    }

    @Test
    fun emptyHistoryProducesNoneAndDailyErrorDoesNotHideIt() = runTest {
        val viewModel = HomeViewModel(
            FakeBibleRepository(failDaily = true),
            FakeUserDataRepository(),
            clock = { 1_700_000_000_000L },
            ioDispatcher = Dispatchers.Main
        )
        viewModel.refresh()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.dailyVerse is DailyVerseSection.Error)
        assertTrue(viewModel.uiState.value.lastRead is LastReadSection.None)
    }

    @Test
    fun toggleBookmarkAndRefreshOnDateChange() = runTest {
        var now = 1_700_000_000_000L
        val userRepository = FakeUserDataRepository()
        val viewModel = HomeViewModel(
            FakeBibleRepository(),
            userRepository,
            clock = { now },
            ioDispatcher = Dispatchers.Main
        )
        viewModel.refresh()
        advanceUntilIdle()
        val first = (viewModel.uiState.value.dailyVerse as DailyVerseSection.Success).verse
        viewModel.toggleBookmark()
        advanceUntilIdle()
        assertTrue(userRepository.bookmarks.value.isNotEmpty())

        now += 86_400_000L
        viewModel.refresh()
        advanceUntilIdle()
        val second = (viewModel.uiState.value.dailyVerse as DailyVerseSection.Success).verse
        assertTrue(first != second)
    }

    private class FakeBibleRepository(
        private val failDaily: Boolean = false
    ) : BibleRepository {
        override fun getBooks(): Flow<List<BookEntity>> = flowOf(
            listOf(BookEntity("JHN", "Jean", "NT", 43, 21))
        )
        override fun getBooksByTestament(testament: String): Flow<List<BookEntity>> = getBooks()
        override suspend fun getBook(bookPosition: Int): BookEntity? =
            if (bookPosition == 43) BookEntity("JHN", "Jean", "NT", 43, 21) else null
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
            if (failDaily) null
            else Verse(
                1,
                "Jean",
                "$chapter:$verse",
                "Texte du verset",
                "Louis Segond 1910",
                bookPosition,
                chapter,
                verse
            )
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
