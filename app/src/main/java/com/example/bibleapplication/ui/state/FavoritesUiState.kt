package com.example.bibleapplication.ui.state

import androidx.annotation.StringRes
import com.example.bibleapplication.R
import com.example.bibleapplication.model.FavoriteItem

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data class Success(val items: List<FavoriteItem>) : FavoritesUiState
    data object Empty : FavoritesUiState
    data class Error(@param:StringRes val messageResId: Int = R.string.favorites_error) : FavoritesUiState
}
