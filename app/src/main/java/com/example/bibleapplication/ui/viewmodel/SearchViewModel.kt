package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bibleapplication.R
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.ui.search.ReferenceBook
import com.example.bibleapplication.ui.search.ReferenceParser
import com.example.bibleapplication.ui.search.SearchQueryBuilder
import com.example.bibleapplication.ui.state.SearchUiState
import java.util.logging.Level
import java.util.logging.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: BibleRepository
) : ViewModel() {
    val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()
    private val retryTrigger = MutableStateFlow(0)
    private var referenceBooksCache: List<ReferenceBook>? = null

    init {
        viewModelScope.launch {
            var previousText: String? = null
            query.combine(retryTrigger) { text, retry -> text to retry }
                .distinctUntilChanged()
                .flatMapLatest { (text, _) ->
                    val shouldDebounce = text != previousText
                    previousText = text
                    flow {
                        val ftsQuery = SearchQueryBuilder.build(text)
                        val reference = parseReference(text)
                        val book = parseBook(text)
                        val validReference = reference?.takeIf { target ->
                            target.verse == null || repository.getVerse(
                                target.bookId,
                                target.chapter,
                                target.verse
                            ) != null
                        }
                        if (ftsQuery == null) {
                            emit(
                                validReference?.let { SearchUiState.ReferenceOnly(it) }
                                    ?: book?.let { SearchUiState.BookOnly(it) }
                                    ?: SearchUiState.Idle
                            )
                            return@flow
                        }
                        emit(SearchUiState.Loading)
                        if (shouldDebounce) delay(DEBOUNCE_MILLIS)
                        val total = repository.countSearch(ftsQuery)
                        val items = repository.searchVerses(ftsQuery, RESULT_LIMIT).first()
                        emit(
                            if (total == 0 && validReference == null) {
                                SearchUiState.Empty
                            } else if (total == 0 && validReference != null) {
                                SearchUiState.ReferenceOnly(validReference)
                            } else if (total == 0 && validReference == null && book != null) {
                                SearchUiState.BookOnly(book)
                            } else SearchUiState.Results(
                                items = items,
                                total = total,
                                truncated = total > items.size,
                                reference = validReference
                            )
                        )
                    }.catch { exception ->
                        if (exception is CancellationException) throw exception
                        logger.log(Level.SEVERE, "Unable to search the Bible", exception)
                        emit(SearchUiState.Error(R.string.search_error_message))
                    }.map { state -> text to state }
                }
                .collect { (text, state) ->
                    if (query.value == text) _uiState.value = state
                }
        }
    }

    fun onQueryChanged(value: String) {
        if (query.value != value) {
            _uiState.value = if (SearchQueryBuilder.build(value) == null) {
                SearchUiState.Idle
            } else {
                SearchUiState.Loading
            }
        }
        savedStateHandle[QUERY_KEY] = value
    }

    fun retry() {
        retryTrigger.value++
    }

    private suspend fun parseReference(text: String) =
        ReferenceParser.parse(text, referenceBooks())

    private suspend fun parseBook(text: String) =
        ReferenceParser.parseBook(text, referenceBooks())

    private suspend fun referenceBooks(): List<ReferenceBook> =
        referenceBooksCache ?: repository.getBooks().first()
            .map { book ->
                ReferenceBook(
                    id = book.id,
                    name = book.name,
                    position = book.position,
                    chapterCount = book.chapterCount
                )
            }
            .also { referenceBooksCache = it }

    private companion object {
        const val QUERY_KEY = "searchQuery"
        const val DEBOUNCE_MILLIS = 300L
        const val RESULT_LIMIT = 200
        val logger: Logger = Logger.getLogger(SearchViewModel::class.java.name)
    }
}
