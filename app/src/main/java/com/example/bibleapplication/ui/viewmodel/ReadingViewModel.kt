package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.bibleapplication.R
import com.example.bibleapplication.data.repository.BibleRepository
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
import kotlinx.coroutines.launch

class ReadingViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: BibleRepository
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

    private var loadJob: Job? = null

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
        _bookmarkedIds.value = _bookmarkedIds.value.let { current ->
            if (verseId in current) current - verseId else current + verseId
        }
    }

    private companion object {
        const val BOOK_ID_ARGUMENT = "bookId"
        const val CHAPTER_ARGUMENT = "chapter"
        const val VERSE_ARGUMENT = "verse"
        const val TARGET_VERSE_SCROLL_CONSUMED = "targetVerseScrollConsumed"
        val logger: Logger = Logger.getLogger(ReadingViewModel::class.java.name)
    }
}
