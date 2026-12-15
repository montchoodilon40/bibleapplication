package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.UserDataRepository
import com.example.bibleapplication.model.HistoryItem
import com.example.bibleapplication.ui.state.HistoryUiState
import java.util.logging.Level
import java.util.logging.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.withContext

class HistoryViewModel(
    private val bibleRepository: BibleRepository,
    private val userDataRepository: UserDataRepository,
    private val ioDispatcher: CoroutineContext = Dispatchers.IO
) : ViewModel() {
    private val _uiState = MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            userDataRepository.observeHistory(100)
                .catch { exception ->
                    logger.log(Level.SEVERE, "Unable to observe history", exception)
                    _uiState.value = HistoryUiState.Error()
                }
                .collect { history ->
                    if (history.isEmpty()) {
                        _uiState.value = HistoryUiState.Empty
                        return@collect
                    }
                    val items = withContext(ioDispatcher) {
                        history.sortedByDescending { it.openedAt }.mapNotNull { entry ->
                            bibleRepository.getBook(entry.bookPosition)?.let { book ->
                                HistoryItem(
                                    entry.bookPosition,
                                    entry.chapter,
                                    book.name,
                                    entry.openedAt
                                )
                            }
                        }
                    }
                    _uiState.value =
                        if (items.isEmpty()) HistoryUiState.Empty
                        else HistoryUiState.Success(items)
                }
        }
    }

    fun remove(item: HistoryItem) {
        viewModelScope.launch {
            try {
                userDataRepository.removeHistoryItem(item.bookPosition, item.chapter)
            } catch (exception: Exception) {
                logger.log(Level.WARNING, "Unable to remove history item", exception)
            }
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            try {
                userDataRepository.clearHistory()
            } catch (exception: Exception) {
                logger.log(Level.WARNING, "Unable to clear history", exception)
            }
        }
    }

    private companion object {
        val logger = Logger.getLogger(HistoryViewModel::class.java.name)
    }
}
