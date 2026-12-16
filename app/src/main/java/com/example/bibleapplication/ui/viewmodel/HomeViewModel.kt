package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibleapplication.R
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.UserDataRepository
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.home.DailyVersePicker
import com.example.bibleapplication.ui.home.DailyVerseRefs
import com.example.bibleapplication.ui.state.DailyVerseSection
import com.example.bibleapplication.ui.state.HomeUiState
import com.example.bibleapplication.ui.state.LastReadSection
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(
    private val bibleRepository: BibleRepository,
    private val userDataRepository: UserDataRepository,
    private val clock: () -> Long = System::currentTimeMillis,
    private val ioDispatcher: CoroutineContext = Dispatchers.IO,
    private val latencyLogger: (String) -> Unit = {}
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var dailyJob: Job? = null
    private var bookmarkJob: Job? = null

    init {
        observeLastRead()
    }

    fun refresh() {
        dailyJob?.cancel()
        bookmarkJob?.cancel()
        dailyJob = viewModelScope.launch {
            latencyLogger("HomeViewModel.refresh started")
            _uiState.value = _uiState.value.copy(dailyVerse = DailyVerseSection.Loading)
            try {
                val (ref, verse) = withContext(ioDispatcher) {
                    val index = DailyVersePicker.fromMillis(clock(), DailyVerseRefs.refs.size)
                    val ref = DailyVerseRefs.refs[index]
                    ref to bibleRepository.getVerseByPosition(
                        ref.bookPosition,
                        ref.chapter,
                        ref.verse
                    )
                }
                if (verse == null) {
                    _uiState.value = _uiState.value.copy(
                        dailyVerse = DailyVerseSection.Error(R.string.reading_error_message)
                    )
                    return@launch
                }
                observeBookmark(ref.bookPosition, ref.chapter, ref.verse, verse)
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(
                    dailyVerse = DailyVerseSection.Error(R.string.reading_error_message)
                )
            } finally {
                latencyLogger("HomeViewModel.refresh finished")
            }
        }

    }

    private fun observeBookmark(
        bookPosition: Int,
        chapter: Int,
        verseNumber: Int,
        verse: Verse
    ) {
        bookmarkJob?.cancel()
        bookmarkJob = viewModelScope.launch {
            try {
                userDataRepository.observeBookmarksForChapter(bookPosition, chapter)
                    .collect { items ->
                        val exists = items.any { it.verse == verseNumber }
                        _uiState.value = _uiState.value.copy(
                            dailyVerse = DailyVerseSection.Success(verse, exists)
                        )
                    }
            } catch (exception: CancellationException) {
                throw exception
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

    private fun observeLastRead() {
        viewModelScope.launch {
            userDataRepository.observeHistory(1).collect { history ->
                val item = history.firstOrNull()
                if (item == null) {
                    _uiState.value = _uiState.value.copy(lastRead = LastReadSection.None)
                } else {
                    val book = withContext(ioDispatcher) {
                        bibleRepository.getBook(item.bookPosition)
                    }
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
