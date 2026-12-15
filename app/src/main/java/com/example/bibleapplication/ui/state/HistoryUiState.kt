package com.example.bibleapplication.ui.state

import androidx.annotation.StringRes
import com.example.bibleapplication.R
import com.example.bibleapplication.model.HistoryItem

sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data class Success(val items: List<HistoryItem>) : HistoryUiState
    data object Empty : HistoryUiState
    data class Error(@param:StringRes val messageResId: Int = R.string.history_error) : HistoryUiState
}
