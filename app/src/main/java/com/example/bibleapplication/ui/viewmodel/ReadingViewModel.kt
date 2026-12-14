package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibleapplication.R
import com.example.bibleapplication.data.repository.BibleRepository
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
    private val repository: BibleRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<ReadingUiState>(ReadingUiState.Loading)
    val uiState: StateFlow<ReadingUiState> = _uiState.asStateFlow()

    private val _bookmarkedIds = MutableStateFlow<Set<Int>>(emptySet())
    val bookmarkedIds: StateFlow<Set<Int>> = _bookmarkedIds.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadChapter(DEFAULT_BOOK_POSITION, DEFAULT_CHAPTER)
    }

    fun loadChapter(bookId: Int, chapter: Int) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = ReadingUiState.Loading
            try {
                val book = repository.getBooks().first()
                    .firstOrNull { it.position == bookId }
                    ?: error("No book found at position $bookId")
                val verses = repository.getVersesByChapter(book.id, chapter).first()
                _uiState.value = ReadingUiState.Success(
                    bookName = book.name,
                    chapter = chapter,
                    verses = verses
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                logger.log(
                    Level.SEVERE,
                    "Unable to load book position $bookId, chapter $chapter",
                    exception
                )
                _uiState.value = ReadingUiState.Error(R.string.reading_error_message)
            }
        }
    }

    fun toggleBookmark(verseId: Int) {
        _bookmarkedIds.value = _bookmarkedIds.value.let { current ->
            if (verseId in current) current - verseId else current + verseId
        }
    }

    private companion object {
        const val DEFAULT_BOOK_POSITION = 1
        const val DEFAULT_CHAPTER = 1
        val logger: Logger = Logger.getLogger(ReadingViewModel::class.java.name)
    }
}
