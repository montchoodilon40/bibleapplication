package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibleapplication.R
import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.ui.state.BooksUiState
import java.util.logging.Level
import java.util.logging.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BooksViewModel(
    private val repository: BibleRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<BooksUiState>(BooksUiState.Loading)
    val uiState: StateFlow<BooksUiState> = _uiState.asStateFlow()

    init {
        loadBooks()
    }

    fun loadBooks() {
        viewModelScope.launch {
            _uiState.value = BooksUiState.Loading
            try {
                repository.getBooks().collect { books ->
                    _uiState.value = BooksUiState.Success(
                        oldTestament = books.filter { it.testament == OLD_TESTAMENT },
                        newTestament = books.filter { it.testament == NEW_TESTAMENT }
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                logger.log(Level.SEVERE, "Unable to load Bible books", exception)
                _uiState.value = BooksUiState.Error(R.string.books_error_message)
            }
        }
    }

    private companion object {
        const val OLD_TESTAMENT = "AT"
        const val NEW_TESTAMENT = "NT"
        val logger: Logger = Logger.getLogger(BooksViewModel::class.java.name)
    }
}
