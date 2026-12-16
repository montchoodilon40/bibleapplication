package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.bibleapplication.R
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.FakeUserDataRepository
import com.example.bibleapplication.data.repository.UserDataRepository
import com.example.bibleapplication.data.formatting.ShareVerse
import com.example.bibleapplication.data.formatting.VerseShareTextBuilder
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.navigation.ChapterNavigator
import com.example.bibleapplication.ui.navigation.ChapterRef
import com.example.bibleapplication.ui.state.ReadingUiState
import java.util.logging.Level
import java.util.logging.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ReadingViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: BibleRepository,
    private val userDataRepository: UserDataRepository = FakeUserDataRepository()
) : ViewModel() {
    private var currentRef = ChapterRef(
        bookPosition = checkNotNull(savedStateHandle[BOOK_ID_ARGUMENT]) {
            "Missing navigation argument: $BOOK_ID_ARGUMENT"
        },
        chapter = checkNotNull(savedStateHandle[CHAPTER_ARGUMENT]) {
            "Missing navigation argument: $CHAPTER_ARGUMENT"
        }
    )
    private val savedStateHandle = savedStateHandle
    private var targetVerse: Int? =
        savedStateHandle.get<Int>(VERSE_ARGUMENT)?.takeIf { it > 0 }
    private var chapterCountsByPosition: Map<Int, Int>? = null
    private var bookNamesByPosition: Map<Int, String> = emptyMap()

    private val _uiState = MutableStateFlow<ReadingUiState>(ReadingUiState.Loading)
    val uiState: StateFlow<ReadingUiState> = _uiState.asStateFlow()

    private val _bookmarkedIds = MutableStateFlow<Set<Int>>(emptySet())
    val bookmarkedIds: StateFlow<Set<Int>> = _bookmarkedIds.asStateFlow()

    private val _selectedVerseNumbers = MutableStateFlow(
        savedStateHandle.get<ArrayList<Int>>(SELECTED_VERSE_NUMBERS)
            .orEmpty()
            .filter { it > 0 }
            .toSet()
    )
    val selectedVerseNumbers: StateFlow<Set<Int>> = _selectedVerseNumbers.asStateFlow()

    private var loadJob: Job? = null
    private var bookmarkJob: Job? = null
    private val recordedHistory = mutableSetOf<ChapterRef>()

    init {
        loadChapter(currentRef)
    }

    fun loadChapter(bookId: Int, chapter: Int) {
        loadChapter(ChapterRef(bookId, chapter))
    }

    fun onPreviousClick() {
        val previous = (_uiState.value as? ReadingUiState.Success)?.previous ?: return
        navigateTo(previous)
    }

    fun onNextClick() {
        val next = ChapterNavigator.neighbors(
            current = currentRef,
            chapterCountsByPosition = chapterCountsByPosition.orEmpty()
        ).next ?: return
        navigateTo(next)
    }

    private fun navigateTo(destination: ChapterRef) {
        clearSelection()
        currentRef = destination
        savedStateHandle[BOOK_ID_ARGUMENT] = destination.bookPosition
        savedStateHandle[CHAPTER_ARGUMENT] = destination.chapter
        targetVerse = null
        savedStateHandle[VERSE_ARGUMENT] = -1
        savedStateHandle[TARGET_VERSE_SCROLL_CONSUMED] = true
        loadChapter(destination)
    }

    fun onTargetVerseScrollComplete() {
        savedStateHandle[TARGET_VERSE_SCROLL_CONSUMED] = true
        val success = _uiState.value as? ReadingUiState.Success ?: return
        if (success.targetVerseScrollPending) {
            _uiState.value = success.copy(targetVerseScrollPending = false)
        }
    }

    private fun loadChapter(destination: ChapterRef) {
        loadJob?.cancel()
        bookmarkJob?.cancel()
        bookmarkJob = viewModelScope.launch {
            userDataRepository.observeBookmarksForChapter(
                destination.bookPosition,
                destination.chapter
            ).map { bookmarks ->
                bookmarks.map { it.verse }.toSet()
            }.collect { _bookmarkedIds.value = it }
        }
        loadJob = viewModelScope.launch {
            _uiState.value = ReadingUiState.Loading
            try {
                val counts = chapterCountsByPosition
                    ?: repository.getChapterCountsByPosition().also {
                        chapterCountsByPosition = it
                    }
                if (bookNamesByPosition.isEmpty()) {
                    bookNamesByPosition = repository.getBooks().first()
                        .associate { it.position to it.name }
                }
                val book = repository.getBook(destination.bookPosition)
                    ?: error("No book found at position ${destination.bookPosition}")
                val verses = repository.getVersesByChapter(book.id, destination.chapter).first()
                val neighbors = ChapterNavigator.neighbors(destination, counts)
                if (destination != currentRef) return@launch
                _uiState.value = ReadingUiState.Success(
                    bookName = book.name,
                    chapter = destination.chapter,
                    verses = verses,
                    previous = neighbors.previous,
                    previousBookName = neighbors.previous?.let { bookNamesByPosition[it.bookPosition] },
                    next = neighbors.next,
                    nextBookName = neighbors.next?.let { bookNamesByPosition[it.bookPosition] },
                    targetVerse = targetVerse,
                    targetVerseScrollPending = targetVerse != null &&
                        savedStateHandle.get<Boolean>(TARGET_VERSE_SCROLL_CONSUMED) != true
                )
                if (recordedHistory.add(destination)) {
                    try {
                        userDataRepository.recordChapterOpened(
                            destination.bookPosition,
                            destination.chapter
                        )
                    } catch (exception: Exception) {
                        logger.log(
                            Level.WARNING,
                            "Unable to record chapter history",
                            exception
                        )
                    }
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (destination != currentRef) return@launch
                logger.log(
                    Level.SEVERE,
                    "Unable to load book position ${destination.bookPosition}, chapter ${destination.chapter}",
                    exception
                )
                _uiState.value = ReadingUiState.Error(R.string.reading_error_message)
            }
        }
    }

    fun reloadChapter() {
        loadChapter(currentRef)
    }

    fun toggleBookmark(verseId: Int) {
        val success = _uiState.value as? ReadingUiState.Success ?: return
        val verse = success.verses.firstOrNull { it.id == verseId } ?: return
        viewModelScope.launch {
            try {
                userDataRepository.toggleBookmark(
                    currentRef.bookPosition,
                    currentRef.chapter,
                    verse.verse
                )
            } catch (exception: Exception) {
                logger.log(Level.WARNING, "Unable to update bookmark", exception)
            }
        }
    }

    fun onVerseLongPress(verse: Verse) {
        if (!isCurrentChapterVerse(verse)) return
        updateSelection(_selectedVerseNumbers.value + verse.verse)
    }

    fun onVerseToggle(verse: Verse) {
        if (_selectedVerseNumbers.value.isEmpty() || !isCurrentChapterVerse(verse)) return
        val selected = _selectedVerseNumbers.value
        updateSelection(
            if (verse.verse in selected) selected - verse.verse else selected + verse.verse
        )
    }

    fun clearSelection() {
        updateSelection(emptySet())
    }

    fun onScreenExit() {
        clearSelection()
    }

    fun toggleSelectedBookmarks() {
        val selected = _selectedVerseNumbers.value
        if (selected.isEmpty()) return
        viewModelScope.launch {
            try {
                userDataRepository.toggleBookmarks(
                    currentRef.bookPosition,
                    currentRef.chapter,
                    selected
                )
            } catch (exception: Exception) {
                logger.log(Level.WARNING, "Unable to update selected bookmarks", exception)
            }
        }
    }

    fun buildSelectedShareText(referenceFormat: String): String? {
        val selected = _selectedVerseNumbers.value
        if (selected.isEmpty()) return null
        val success = _uiState.value as? ReadingUiState.Success ?: return null
        val selectedVerses = success.verses
            .filter { it.verse in selected }
            .map { ShareVerse(it.verse, it.text) }
        if (selectedVerses.isEmpty()) return null
        val firstVerse = success.verses.firstOrNull() ?: return null
        return VerseShareTextBuilder.build(
            bookName = success.bookName,
            chapter = success.chapter,
            translation = firstVerse.translation,
            selectedVerses = selectedVerses,
            referenceFormat = referenceFormat
        )
    }

    private fun isCurrentChapterVerse(verse: Verse): Boolean =
        (_uiState.value as? ReadingUiState.Success)
            ?.verses
            ?.any { it.verse == verse.verse } == true

    private fun updateSelection(selected: Set<Int>) {
        _selectedVerseNumbers.value = selected
        savedStateHandle[SELECTED_VERSE_NUMBERS] = ArrayList(selected.sorted())
    }

    private companion object {
        const val BOOK_ID_ARGUMENT = "bookId"
        const val CHAPTER_ARGUMENT = "chapter"
        const val VERSE_ARGUMENT = "verse"
        const val TARGET_VERSE_SCROLL_CONSUMED = "targetVerseScrollConsumed"
        const val SELECTED_VERSE_NUMBERS = "selectedVerseNumbers"
        val logger: Logger = Logger.getLogger(ReadingViewModel::class.java.name)
    }
}
