package com.example.bibleapplication.data.repository

import com.example.bibleapplication.data.user.BookmarkEntity
import com.example.bibleapplication.data.user.HistoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeUserDataRepository : UserDataRepository {
    val bookmarks = MutableStateFlow<List<BookmarkEntity>>(emptyList())
    val history = MutableStateFlow<List<HistoryEntity>>(emptyList())

    override fun observeBookmarks(): Flow<List<BookmarkEntity>> = bookmarks

    override fun observeBookmarksForChapter(
        bookPosition: Int,
        chapter: Int
    ): Flow<List<BookmarkEntity>> =
        bookmarks.map { items ->
            items.filter {
                it.bookPosition == bookPosition && it.chapter == chapter
            }
        }

    override suspend fun addBookmark(bookPosition: Int, chapter: Int, verse: Int) {
        val item = BookmarkEntity(
            bookPosition,
            chapter,
            verse,
            System.currentTimeMillis()
        )
        bookmarks.value = (bookmarks.value.filterNot {
            it.bookPosition == bookPosition && it.chapter == chapter && it.verse == verse
        } + item)
    }

    override suspend fun removeBookmark(bookPosition: Int, chapter: Int, verse: Int) {
        bookmarks.value = bookmarks.value.filterNot {
            it.bookPosition == bookPosition && it.chapter == chapter && it.verse == verse
        }
    }

    override suspend fun toggleBookmark(bookPosition: Int, chapter: Int, verse: Int) {
        if (bookmarks.value.any {
                it.bookPosition == bookPosition && it.chapter == chapter && it.verse == verse
            }) removeBookmark(bookPosition, chapter, verse)
        else addBookmark(bookPosition, chapter, verse)
    }

    override suspend fun toggleBookmarks(
        bookPosition: Int,
        chapter: Int,
        verses: Set<Int>
    ) {
        if (verses.isEmpty()) return
        val matching = bookmarks.value.filter {
            it.bookPosition == bookPosition && it.chapter == chapter && it.verse in verses
        }
        val current = matching.map { it.verse }.toSet()
        bookmarks.value = if (current.containsAll(verses)) {
            bookmarks.value.filterNot {
                it.bookPosition == bookPosition && it.chapter == chapter && it.verse in verses
            }
        } else {
            val now = System.currentTimeMillis()
            bookmarks.value + verses.asSequence()
                .filterNot { it in current }
                .map { BookmarkEntity(bookPosition, chapter, it, now) }
                .toList()
        }
    }

    override suspend fun clearBookmarks() {
        bookmarks.value = emptyList()
    }

    override fun observeHistory(limit: Int): Flow<List<HistoryEntity>> =
        history.map { items ->
            items.sortedByDescending { it.openedAt }.take(limit)
        }

    override suspend fun recordChapterOpened(bookPosition: Int, chapter: Int) {
        val now = System.currentTimeMillis()
        history.value = history.value.filterNot {
            it.bookPosition == bookPosition && it.chapter == chapter
        } + HistoryEntity(bookPosition, chapter, now)
        history.value = history.value
            .sortedByDescending { it.openedAt }
            .take(100)
    }

    override suspend fun removeHistoryItem(bookPosition: Int, chapter: Int) {
        history.value = history.value.filterNot {
            it.bookPosition == bookPosition && it.chapter == chapter
        }
    }

    override suspend fun clearHistory() {
        history.value = emptyList()
    }
}
