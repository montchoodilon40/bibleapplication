package com.example.bibleapplication.ui.state

import androidx.annotation.StringRes
import com.example.bibleapplication.data.local.BookEntity

sealed interface BooksUiState {
    data object Loading : BooksUiState

    data class Success(
        val oldTestament: List<BookEntity>,
        val newTestament: List<BookEntity>
    ) : BooksUiState

    data class Error(
        @param:StringRes val messageResId: Int
    ) : BooksUiState
}
