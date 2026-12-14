package com.example.bibleapplication.ui.state

import androidx.annotation.StringRes
import com.example.bibleapplication.model.Verse

sealed interface ReadingUiState {
    data object Loading : ReadingUiState

    data class Success(
        val bookName: String,
        val chapter: Int,
        val verses: List<Verse>
    ) : ReadingUiState

    data class Error(
        @param:StringRes val messageResId: Int
    ) : ReadingUiState
}
