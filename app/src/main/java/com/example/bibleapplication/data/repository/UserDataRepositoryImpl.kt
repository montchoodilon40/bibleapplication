package com.example.bibleapplication.data.repository

import com.example.bibleapplication.data.user.BookmarkDao
import com.example.bibleapplication.data.user.BookmarkEntity
import com.example.bibleapplication.data.user.HistoryDao
import com.example.bibleapplication.data.user.HistoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class UserDataRepositoryImpl(
    private val bookmarkDao: BookmarkDao,
    private val historyDao: HistoryDao
) : UserDataRepository {
    override fun observeBookmarks(): Flow<List<BookmarkEntity>> =
        bookmarkDao.observeAll()

    override fun observeBookmarksForChapter(
        bookPosition: Int,
        chapter: Int
    ): Flow<List<BookmarkEntity>> =
        bookmarkDao.observeForChapter(bookPosition, chapter)

    override suspend fun addBookmark(bookPosition: Int, chapter: Int, verse: Int) {
        bookmarkDao.insert(
            BookmarkEntity(bookPosition, chapter, verse, System.currentTimeMillis())
        )
    }

    override suspend fun removeBookmark(bookPosition: Int, chapter: Int, verse: Int) {
        bookmarkDao.delete(bookPosition, chapter, verse)
    }

    override suspend fun toggleBookmark(bookPosition: Int, chapter: Int, verse: Int) {
        val exists = bookmarkDao.observeForChapter(bookPosition, chapter).first()
            .any { it.verse == verse }
        if (exists) removeBookmark(bookPosition, chapter, verse)
        else addBookmark(bookPosition, chapter, verse)
    }

    override suspend fun toggleBookmarks(
        bookPosition: Int,
        chapter: Int,
        verses: Set<Int>
    ) {
        bookmarkDao.toggleBookmarks(bookPosition, chapter, verses.sorted())
    }

    override suspend fun clearBookmarks() {
        bookmarkDao.deleteAll()
    }

    override fun observeHistory(limit: Int): Flow<List<HistoryEntity>> =
        historyDao.observeRecent(limit)

    override suspend fun recordChapterOpened(bookPosition: Int, chapter: Int) {
        historyDao.upsert(
            HistoryEntity(bookPosition, chapter, System.currentTimeMillis())
        )
        historyDao.purgeToMostRecent100()
    }

    override suspend fun removeHistoryItem(bookPosition: Int, chapter: Int) {
        historyDao.delete(bookPosition, chapter)
    }

    override suspend fun clearHistory() {
        historyDao.clear()
    }
}
