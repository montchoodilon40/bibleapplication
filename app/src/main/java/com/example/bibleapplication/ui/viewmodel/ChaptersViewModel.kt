package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibleapplication.R
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.ui.state.ChaptersUiState
import java.util.logging.Level
import java.util.logging.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChaptersViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: BibleRepository
) : ViewModel() {
    private val bookId: Int = checkNotNull(savedStateHandle[BOOK_ID_ARGUMENT]) {
        "Missing navigation argument: $BOOK_ID_ARGUMENT"
    }

    private val _uiState = MutableStateFlow<ChaptersUiState>(ChaptersUiState.Loading)
    val uiState: StateFlow<ChaptersUiState> = _uiState.asStateFlow()

    init {
        loadBook()
    }

    fun loadBook() {
        viewModelScope.launch {
            _uiState.value = ChaptersUiState.Loading
            try {
                val book = repository.getBook(bookId)
                    ?: error("No book found at position $bookId")
                _uiState.value = ChaptersUiState.Success(
                    bookName = book.name,
                    chapterCount = book.chapterCount
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                logger.log(Level.SEVERE, "Unable to load book at position $bookId", exception)
                _uiState.value = ChaptersUiState.Error(R.string.chapters_error_message)
            }
        }
    }

    private companion object {
        const val BOOK_ID_ARGUMENT = "bookId"
        val logger: Logger = Logger.getLogger(ChaptersViewModel::class.java.name)
    }
}
