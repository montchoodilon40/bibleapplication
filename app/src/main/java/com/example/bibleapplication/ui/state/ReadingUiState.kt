package com.example.bibleapplication.ui.state

import androidx.annotation.StringRes
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.navigation.ChapterRef

sealed interface ReadingUiState {
    data object Loading : ReadingUiState

    data class Success(
        val bookName: String,
        val chapter: Int,
        val verses: List<Verse>,
        val previous: ChapterRef? = null,
        val previousBookName: String? = null,
        val next: ChapterRef? = null,
        val nextBookName: String? = null,
        val targetVerse: Int? = null,
        val targetVerseScrollPending: Boolean = false
    ) : ReadingUiState

    data class Error(
        @param:StringRes val messageResId: Int
    ) : ReadingUiState
}
