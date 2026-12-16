package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibleapplication.R
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.UserDataRepository
import com.example.bibleapplication.ui.home.DailyVersePicker
import com.example.bibleapplication.ui.home.DailyVerseRefs
import com.example.bibleapplication.ui.state.DailyVerseSection
import com.example.bibleapplication.ui.state.HomeUiState
import com.example.bibleapplication.ui.state.LastReadSection
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class HomeViewModel(
    private val bibleRepository: BibleRepository,
    private val userDataRepository: UserDataRepository,
    private val clock: () -> Long = System::currentTimeMillis
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var dailyJob: Job? = null
    private var currentDaily: com.example.bibleapplication.model.Verse? = null

    init {
        observeLastRead()
        refresh()
    }

    fun refresh() {
        dailyJob?.cancel()
        dailyJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(dailyVerse = DailyVerseSection.Loading)
            try {
                val index = DailyVersePicker.fromMillis(clock(), DailyVerseRefs.refs.size)
                val ref = DailyVerseRefs.refs[index]
                val verse = bibleRepository.getVerseByPosition(
                    ref.bookPosition,
                    ref.chapter,
                    ref.verse
                )
                if (verse == null) {
                    _uiState.value = _uiState.value.copy(
                        dailyVerse = DailyVerseSection.Error(R.string.reading_error_message)
                    )
                    return@launch
                }
                currentDaily = verse
                observeBookmark(ref.bookPosition, ref.chapter, ref.verse)
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    dailyVerse = DailyVerseSection.Error(R.string.reading_error_message)
                )
            }
        }
    }

    fun toggleBookmark() {
        val success = (_uiState.value.dailyVerse as? DailyVerseSection.Success) ?: return
        val verse = success.verse
        viewModelScope.launch {
            try {
                userDataRepository.toggleBookmark(
                    verse.bookPosition,
                    verse.chapter,
                    verse.verse
                )
            } catch (_: Exception) {
            }
        }
    }

    private fun observeBookmark(bookPosition: Int, chapter: Int, verse: Int) {
        viewModelScope.launch {
            userDataRepository.observeBookmarksForChapter(bookPosition, chapter).collect { items ->
                val exists = items.any { it.verse == verse }
                val daily = currentDaily ?: return@collect
                _uiState.value = _uiState.value.copy(
                    dailyVerse = DailyVerseSection.Success(daily, exists)
                )
            }
        }
    }

    private fun observeLastRead() {
        viewModelScope.launch {
            userDataRepository.observeHistory(1).collect { history ->
                val item = history.firstOrNull()
                if (item == null) {
                    _uiState.value = _uiState.value.copy(lastRead = LastReadSection.None)
                } else {
                    val book = bibleRepository.getBook(item.bookPosition)
                    _uiState.value = _uiState.value.copy(
                        lastRead = if (book == null) LastReadSection.None
                        else LastReadSection.Success(
                            item.bookPosition,
                            book.name,
                            item.chapter,
                            item.openedAt
                        )
                    )
                }
            }
        }
    }
}
