package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.example.bibleapplication.R
import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.data.formatting.ShareVerse
import com.example.bibleapplication.data.repository.FakeUserDataRepository
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.ui.state.ReadingUiState
import com.example.bibleapplication.ui.navigation.ChapterRef
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class ReadingViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun loadChapterEmitsLoadingThenSuccess() = runTest {
        val repository = FakeBibleRepository()
        val viewModel = ReadingViewModel(savedStateHandle(), repository)

        advanceUntilIdle()
        assertEquals(ReadingUiState.Loading, viewModel.uiState.value)

        repository.chapterVerses.emit(listOf(TEST_VERSE))
        advanceUntilIdle()

        assertEquals(
            ReadingUiState.Success(
                bookName = "Genèse",
                chapter = 1,
                verses = listOf(TEST_VERSE),
                next = ChapterRef(1, 2),
                nextBookName = "Genèse"
            ),
            viewModel.uiState.value
        )
        assertEquals("GEN", repository.requestedBookId)
        assertEquals(1, repository.requestedChapter)
    }

    @Test
    fun loadChapterEmitsErrorWhenRepositoryFails() = runTest {
        val repository = FakeBibleRepository().apply { failChapterLoad = true }
        val viewModel = ReadingViewModel(savedStateHandle(), repository)

        advanceUntilIdle()

        assertEquals(
            ReadingUiState.Error(R.string.reading_error_message),
            viewModel.uiState.value
        )
    }

    @Test
    fun toggleBookmarkAddsAndRemovesVerseId() = runTest {
        val repository = FakeBibleRepository()
        val viewModel = ReadingViewModel(savedStateHandle(), repository)
        advanceUntilIdle()
        repository.chapterVerses.emit(listOf(TEST_VERSE))
        advanceUntilIdle()

        viewModel.toggleBookmark(TEST_VERSE.id)
        advanceUntilIdle()
        assertTrue(TEST_VERSE.verse in viewModel.bookmarkedIds.value)

        viewModel.toggleBookmark(TEST_VERSE.id)
        advanceUntilIdle()
        assertTrue(TEST_VERSE.verse !in viewModel.bookmarkedIds.value)
    }

    @Test
    fun genesisFiftyNextUpdatesStateAndSavedStateHandleToExodusOne() = runTest {
        val handle = SavedStateHandle(mapOf("bookId" to 1, "chapter" to 50))
        val repository = FakeBibleRepository()
        val viewModel = ReadingViewModel(handle, repository)
        advanceUntilIdle()
        repository.chapterVerses.emit(listOf(TEST_VERSE.copy(
            bookName = "Genèse",
            reference = "50:1"
        )))
        advanceUntilIdle()

        viewModel.onNextClick()
        advanceUntilIdle()
        repository.chapterVerses.emit(listOf(TEST_VERSE.copy(
            bookName = "Exode",
            reference = "1:1"
        )))
        advanceUntilIdle()

        assertEquals(2, handle["bookId"])
        assertEquals(1, handle["chapter"])
        assertEquals(
            "Exode",
            (viewModel.uiState.value as ReadingUiState.Success).bookName
        )
    }

    @Test
    fun exodusOnePreviousUpdatesStateToGenesisFifty() = runTest {
        val handle = SavedStateHandle(mapOf("bookId" to 2, "chapter" to 1))
        val repository = FakeBibleRepository()
        val viewModel = ReadingViewModel(handle, repository)
        advanceUntilIdle()
        repository.chapterVerses.emit(listOf(TEST_VERSE.copy(bookName = "Exode", reference = "1:1")))
        advanceUntilIdle()

        viewModel.onPreviousClick()
        advanceUntilIdle()
        repository.chapterVerses.emit(listOf(TEST_VERSE.copy(bookName = "Genèse", reference = "50:1")))
        advanceUntilIdle()

        assertEquals(1, handle["bookId"])
        assertEquals(50, handle["chapter"])
    }

    @Test
    fun genesisOneAndRevelationTwentyTwoHaveBoundaryNeighbors() = runTest {
        val genesisHandle = SavedStateHandle(mapOf("bookId" to 1, "chapter" to 1))
        val genesisRepository = FakeBibleRepository()
        val genesis = ReadingViewModel(genesisHandle, genesisRepository)
        advanceUntilIdle()
        genesisRepository.chapterVerses.emit(listOf(TEST_VERSE.copy(reference = "1:1")))
        advanceUntilIdle()
        assertNull((genesis.uiState.value as ReadingUiState.Success).previous)

        val apocalypseHandle = SavedStateHandle(mapOf("bookId" to 66, "chapter" to 22))
        val apocalypseRepository = FakeBibleRepository()
        val apocalypse = ReadingViewModel(apocalypseHandle, apocalypseRepository)
        advanceUntilIdle()
        apocalypseRepository.chapterVerses.emit(listOf(TEST_VERSE.copy(
            bookName = "Apocalypse",
            reference = "22:1"
        )))
        advanceUntilIdle()
        assertNull((apocalypse.uiState.value as ReadingUiState.Success).next)
    }

    @Test
    fun rapidNextClicksKeepFinalChapterInStateAndSavedStateHandle() = runTest {
        val handle = SavedStateHandle(mapOf("bookId" to 1, "chapter" to 1))
        val repository = FakeBibleRepository()
        val viewModel = ReadingViewModel(handle, repository)
        advanceUntilIdle()

        viewModel.onNextClick()
        viewModel.onNextClick()
        advanceUntilIdle()
        repository.chapterVerses.emit(listOf(TEST_VERSE.copy(
            bookName = "Genèse",
            reference = "3:1"
        )))
        advanceUntilIdle()

        assertEquals(1, handle["bookId"])
        assertEquals(3, handle["chapter"])
        assertEquals(3, (viewModel.uiState.value as ReadingUiState.Success).chapter)
    }

    @Test
    fun targetedVerseIsExposedAndScrollIsConsumedOnlyOnce() = runTest {
        val handle = SavedStateHandle(
            mapOf("bookId" to 1, "chapter" to 1, "verse" to 2)
        )
        val repository = FakeBibleRepository()
        val viewModel = ReadingViewModel(handle, repository)
        advanceUntilIdle()
        repository.chapterVerses.emit(
            listOf(
                TEST_VERSE.copy(reference = "1:1"),
                TEST_VERSE.copy(id = 102, reference = "1:2")
            )
        )
        advanceUntilIdle()

        val loaded = viewModel.uiState.value as ReadingUiState.Success
        assertEquals(2, loaded.targetVerse)
        assertTrue(loaded.targetVerseScrollPending)

        viewModel.onTargetVerseScrollComplete()

        assertEquals(
            false,
            (viewModel.uiState.value as ReadingUiState.Success).targetVerseScrollPending
        )
        assertEquals(true, handle["targetVerseScrollConsumed"])
    }

    @Test
    fun changingChapterClearsTheTargetVerse() = runTest {
        val handle = SavedStateHandle(
            mapOf("bookId" to 1, "chapter" to 1, "verse" to 2)
        )
        val repository = FakeBibleRepository()
        val viewModel = ReadingViewModel(handle, repository)
        advanceUntilIdle()
        repository.chapterVerses.emit(listOf(TEST_VERSE.copy(reference = "1:1")))
        advanceUntilIdle()

        viewModel.onNextClick()
        advanceUntilIdle()

        assertEquals(-1, handle["verse"])
        assertNull((viewModel.uiState.value as ReadingUiState.Success).targetVerse)
    }

    @Test
    fun persistentBookmarksAddAndRemoveThroughFakeRepository() = runTest {
        val userRepository = FakeUserDataRepository()
        val bibleRepository = FakeBibleRepository()
        val viewModel = ReadingViewModel(
            savedStateHandle(),
            bibleRepository,
            userRepository
        )
        advanceUntilIdle()
        bibleRepository.chapterVerses.emit(listOf(TEST_VERSE))
        advanceUntilIdle()

        viewModel.toggleBookmark(TEST_VERSE.id)
        advanceUntilIdle()
        assertTrue(userRepository.bookmarks.value.any { it.verse == TEST_VERSE.verse })

        viewModel.toggleBookmark(TEST_VERSE.id)
        advanceUntilIdle()
        assertTrue(userRepository.bookmarks.value.none { it.verse == TEST_VERSE.verse })
    }

    @Test
    fun successfulChaptersAreRecordedOnceInHistory() = runTest {
        val userRepository = FakeUserDataRepository()
        val bibleRepository = FakeBibleRepository()
        val viewModel = ReadingViewModel(
            savedStateHandle(),
            bibleRepository,
            userRepository
        )
        advanceUntilIdle()
        bibleRepository.chapterVerses.emit(listOf(TEST_VERSE))
        advanceUntilIdle()
        viewModel.reloadChapter()
        advanceUntilIdle()

        assertEquals(1, userRepository.history.value.size)

        viewModel.onNextClick()
        advanceUntilIdle()
        bibleRepository.chapterVerses.emit(
            listOf(TEST_VERSE.copy(reference = "1:2"))
        )
        advanceUntilIdle()

        assertEquals(2, userRepository.history.value.size)
    }

    @Test
    fun errorChapterIsNotRecordedInHistory() = runTest {
        val userRepository = FakeUserDataRepository()
        val bibleRepository = FakeBibleRepository().apply { failChapterLoad = true }
        ReadingViewModel(savedStateHandle(), bibleRepository, userRepository)
        advanceUntilIdle()

        assertTrue(userRepository.history.value.isEmpty())
    }

    @Test
    fun verseSelectionTogglesAndClearsWhenEmpty() = runTest {
        val repository = readyBibleRepository(testVerse(16), testVerse(17))
        val viewModel = ReadingViewModel(savedStateHandle(), repository)
        advanceUntilIdle()
        val first = testVerse(16)
        val second = testVerse(17)

        viewModel.onVerseLongPress(first)
        viewModel.onVerseLongPress(second)
        assertEquals(setOf(16, 17), viewModel.selectedVerseNumbers.value)

        viewModel.onVerseToggle(first)
        assertEquals(setOf(17), viewModel.selectedVerseNumbers.value)
        viewModel.onVerseToggle(second)
        assertTrue(viewModel.selectedVerseNumbers.value.isEmpty())
        assertEquals(emptyList<Int>(), viewModel.selectedVerseNumbers.value.toList())
    }

    @Test
    fun selectionSurvivesRecreatingViewModelWithSameSavedStateHandle() = runTest {
        val handle = savedStateHandle()
        val firstViewModel = ReadingViewModel(
            handle,
            readyBibleRepository(testVerse(16), testVerse(17))
        )
        advanceUntilIdle()
        firstViewModel.onVerseLongPress(testVerse(16))
        firstViewModel.onVerseLongPress(testVerse(17))

        val recreated = ReadingViewModel(
            handle,
            readyBibleRepository(testVerse(16), testVerse(17))
        )
        assertEquals(setOf(16, 17), recreated.selectedVerseNumbers.value)
    }

    @Test
    fun selectionClearsWhenChapterChangesOrScreenExits() = runTest {
        val viewModel = ReadingViewModel(
            savedStateHandle(),
            readyBibleRepository(testVerse(16), testVerse(17))
        )
        advanceUntilIdle()
        viewModel.onVerseLongPress(testVerse(16))

        viewModel.onNextClick()
        advanceUntilIdle()
        assertTrue(viewModel.selectedVerseNumbers.value.isEmpty())
        viewModel.onVerseLongPress(testVerse(16))
        assertEquals(setOf(16), viewModel.selectedVerseNumbers.value)
        viewModel.onScreenExit()
        assertTrue(viewModel.selectedVerseNumbers.value.isEmpty())
    }

    @Test
    fun groupedBookmarkActionAddsAllWhenNoneAreBookmarked() = runTest {
        val userRepository = FakeUserDataRepository()
        val viewModel = ReadingViewModel(
            savedStateHandle(),
            readyBibleRepository(testVerse(16), testVerse(17)),
            userRepository
        )
        advanceUntilIdle()
        viewModel.onVerseLongPress(testVerse(16))
        viewModel.onVerseLongPress(testVerse(17))

        viewModel.toggleSelectedBookmarks()
        advanceUntilIdle()

        assertEquals(setOf(16, 17), userRepository.bookmarks.value.map { it.verse }.toSet())
    }

    @Test
    fun groupedBookmarkActionRemovesAllWhenAllAreBookmarked() = runTest {
        val userRepository = FakeUserDataRepository()
        userRepository.addBookmark(1, 1, 16)
        userRepository.addBookmark(1, 1, 17)
        val viewModel = ReadingViewModel(
            savedStateHandle(),
            readyBibleRepository(testVerse(16), testVerse(17)),
            userRepository
        )
        advanceUntilIdle()
        viewModel.onVerseLongPress(testVerse(16))
        viewModel.onVerseLongPress(testVerse(17))

        viewModel.toggleSelectedBookmarks()
        advanceUntilIdle()

        assertTrue(userRepository.bookmarks.value.isEmpty())
    }

    @Test
    fun groupedBookmarkActionAddsOnlyMissingFromMixedSelection() = runTest {
        val userRepository = FakeUserDataRepository()
        userRepository.addBookmark(1, 1, 16)
        val viewModel = ReadingViewModel(
            savedStateHandle(),
            readyBibleRepository(testVerse(16), testVerse(17)),
            userRepository
        )
        advanceUntilIdle()
        viewModel.onVerseLongPress(testVerse(16))
        viewModel.onVerseLongPress(testVerse(17))

        viewModel.toggleSelectedBookmarks()
        advanceUntilIdle()

        assertEquals(setOf(16, 17), userRepository.bookmarks.value.map { it.verse }.toSet())
        assertEquals(2, userRepository.bookmarks.value.size)
    }

    @Test
    fun selectedVersesBuildCopyAndShareTextWithFormattedReference() = runTest {
        val viewModel = ReadingViewModel(
            savedStateHandle(),
            readyBibleRepository(testVerse(16, "Texte A"), testVerse(17, "Texte B"))
        )
        advanceUntilIdle()
        viewModel.onVerseLongPress(testVerse(16))
        viewModel.onVerseLongPress(testVerse(17))

        assertEquals(
            "16 Texte A\n17 Texte B\n— Genèse 1:16-17 (Louis Segond 1910)",
            viewModel.buildSelectedShareText(REFERENCE_FORMAT)
        )
        assertEquals(
            viewModel.buildSelectedShareText(REFERENCE_FORMAT),
            viewModel.buildSelectedShareText(REFERENCE_FORMAT)
        )
    }

    private class FakeBibleRepository : BibleRepository {
        val chapterVerses = MutableSharedFlow<List<Verse>>(replay = 1)
        var failChapterLoad = false
        var requestedBookId: String? = null
        var requestedChapter: Int? = null

        override fun getBooks(): Flow<List<BookEntity>> = flowOf(
            listOf(
                BookEntity(
                    id = "GEN",
                    name = "Genèse",
                    testament = "AT",
                    position = 1,
                    chapterCount = 50
                ),
                BookEntity(
                    id = "EXO",
                    name = "Exode",
                    testament = "AT",
                    position = 2,
                    chapterCount = 40
                ),
                BookEntity(
                    id = "REV",
                    name = "Apocalypse",
                    testament = "NT",
                    position = 66,
                    chapterCount = 22
                )
            )
        )

        override fun getBooksByTestament(testament: String): Flow<List<BookEntity>> =
            getBooks()

        override suspend fun getChapterCountsByPosition(): Map<Int, Int> =
            mapOf(1 to 50, 2 to 40, 66 to 22)

        override suspend fun getBook(bookPosition: Int): BookEntity? =
            getBooks().first().firstOrNull { it.position == bookPosition }

        override suspend fun getChapterCount(bookId: String): Int? = 50

        override fun getVersesByChapter(bookId: String, chapter: Int): Flow<List<Verse>> {
            requestedBookId = bookId
            requestedChapter = chapter
            return if (failChapterLoad) {
                flow { throw IllegalStateException("Test repository failure") }
            } else {
                chapterVerses
            }
        }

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
        const val REFERENCE_FORMAT = "— %1\$s %2\$d:%3\$s (%4\$s)"

        fun savedStateHandle() = SavedStateHandle(
            mapOf("bookId" to 1, "chapter" to 1)
        )

        fun readyBibleRepository(vararg verses: Verse) =
            FakeBibleRepository().apply { chapterVerses.tryEmit(verses.toList()) }

        fun testVerse(number: Int, text: String = "Texte $number") = Verse(
            id = 100 + number,
            bookName = "Genèse",
            reference = "1:$number",
            text = text,
            translation = "Louis Segond 1910"
        )

        val TEST_VERSE = Verse(
            id = 101,
            bookName = "Genèse",
            reference = "1:1",
            text = "Au commencement",
            translation = "Louis Segond 1910"
        )
    }
}
