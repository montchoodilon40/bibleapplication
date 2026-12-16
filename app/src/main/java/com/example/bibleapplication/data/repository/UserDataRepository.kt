package com.example.bibleapplication.data.repository

import com.example.bibleapplication.data.user.BookmarkEntity
import com.example.bibleapplication.data.user.HistoryEntity
import kotlinx.coroutines.flow.Flow

interface UserDataRepository {
    fun observeBookmarks(): Flow<List<BookmarkEntity>>
    fun observeBookmarksForChapter(bookPosition: Int, chapter: Int): Flow<List<BookmarkEntity>>
    suspend fun addBookmark(bookPosition: Int, chapter: Int, verse: Int)
    suspend fun removeBookmark(bookPosition: Int, chapter: Int, verse: Int)
    suspend fun toggleBookmark(bookPosition: Int, chapter: Int, verse: Int)
    suspend fun toggleBookmarks(bookPosition: Int, chapter: Int, verses: Set<Int>)
    suspend fun clearBookmarks()
    fun observeHistory(limit: Int = 100): Flow<List<HistoryEntity>>
    suspend fun recordChapterOpened(bookPosition: Int, chapter: Int)
    suspend fun removeHistoryItem(bookPosition: Int, chapter: Int)
    suspend fun clearHistory()
}
