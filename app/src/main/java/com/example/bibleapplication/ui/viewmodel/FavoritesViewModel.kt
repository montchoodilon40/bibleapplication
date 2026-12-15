package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.UserDataRepository
import com.example.bibleapplication.model.FavoriteItem
import com.example.bibleapplication.ui.state.FavoritesUiState
import java.util.logging.Level
import java.util.logging.Logger
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavoritesViewModel(
    private val bibleRepository: BibleRepository,
    private val userDataRepository: UserDataRepository,
    private val ioDispatcher: CoroutineContext = Dispatchers.IO
) : ViewModel() {
    private val _uiState =
        MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userDataRepository.observeBookmarks()
                .catch { exception ->
                    logger.log(Level.SEVERE, "Unable to observe favorites", exception)
                    _uiState.value = FavoritesUiState.Error()
                }
                .collect { bookmarks ->
                    if (bookmarks.isEmpty()) {
                        _uiState.value = FavoritesUiState.Empty
                        return@collect
                    }
                    try {
                        val items = withContext(ioDispatcher) {
                            bookmarks.sortedByDescending { it.createdAt }.mapNotNull { bookmark ->
                                val verse = bibleRepository.getVerseByPosition(
                                    bookmark.bookPosition,
                                    bookmark.chapter,
                                    bookmark.verse
                                )
                                verse?.let {
                                    FavoriteItem(
                                        bookmark.bookPosition,
                                        bookmark.chapter,
                                        bookmark.verse,
                                        "${it.bookName} ${bookmark.chapter}:${bookmark.verse}",
                                        it.text
                                    )
                                }
                            }
                        }
                        _uiState.value =
                            if (items.isEmpty()) FavoritesUiState.Empty
                            else FavoritesUiState.Success(items)
                    } catch (exception: Exception) {
                        logger.log(Level.SEVERE, "Unable to load favorite verses", exception)
                        _uiState.value = FavoritesUiState.Error()
                    }
                }
        }
    }

    fun remove(item: FavoriteItem) {
        viewModelScope.launch {
            try {
                userDataRepository.removeBookmark(item.bookPosition, item.chapter, item.verse)
            } catch (exception: Exception) {
                logger.log(Level.WARNING, "Unable to remove favorite", exception)
            }
        }
    }

    fun restore(item: FavoriteItem) {
        viewModelScope.launch {
            try {
                userDataRepository.addBookmark(item.bookPosition, item.chapter, item.verse)
            } catch (exception: Exception) {
                logger.log(Level.WARNING, "Unable to restore favorite", exception)
            }
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            try {
                userDataRepository.clearBookmarks()
            } catch (exception: Exception) {
                logger.log(Level.WARNING, "Unable to clear favorites", exception)
            }
        }
    }

    private companion object {
        val logger = Logger.getLogger(FavoritesViewModel::class.java.name)
    }
}
