package com.example.bibleapplication.ui.state

import androidx.annotation.StringRes
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.ui.search.ParsedReference
import com.example.bibleapplication.ui.search.ReferenceBook

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState

    data class ReferenceOnly(
        val reference: ParsedReference
    ) : SearchUiState
    data class BookOnly(
        val book: ReferenceBook
    ) : SearchUiState

    data class Results(
        val items: List<SearchResult>,
        val total: Int,
        val truncated: Boolean,
        val reference: ParsedReference? = null
    ) : SearchUiState

    data object Empty : SearchUiState

    data class Error(
        @param:StringRes val messageResId: Int
    ) : SearchUiState
}
