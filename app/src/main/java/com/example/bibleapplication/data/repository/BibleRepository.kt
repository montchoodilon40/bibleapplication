package com.example.bibleapplication.data.repository

import com.example.bibleapplication.data.local.BookEntity
import com.example.bibleapplication.model.SearchResult
import com.example.bibleapplication.model.Verse
import kotlinx.coroutines.flow.Flow

interface BibleRepository {
    fun getBooks(): Flow<List<BookEntity>>

    fun getBooksByTestament(testament: String): Flow<List<BookEntity>>

    suspend fun getBook(bookPosition: Int): BookEntity?

    suspend fun getChapterCountsByPosition(): Map<Int, Int>

    suspend fun getChapterCount(bookId: String): Int?

    fun getVersesByChapter(bookId: String, chapter: Int): Flow<List<Verse>>

    fun searchVerses(ftsQuery: String, limit: Int): Flow<List<SearchResult>>

    suspend fun countSearch(ftsQuery: String): Int

    suspend fun getVerse(bookId: String, chapter: Int, verse: Int): Verse?
    suspend fun getVerseByPosition(bookPosition: Int, chapter: Int, verse: Int): Verse?
}
