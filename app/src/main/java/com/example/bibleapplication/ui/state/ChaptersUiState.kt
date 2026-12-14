package com.example.bibleapplication.ui.state

import androidx.annotation.StringRes

sealed interface ChaptersUiState {
    data object Loading : ChaptersUiState

    data class Success(
        val bookName: String,
        val chapterCount: Int
    ) : ChaptersUiState

    data class Error(
        @param:StringRes val messageResId: Int
    ) : ChaptersUiState
}
