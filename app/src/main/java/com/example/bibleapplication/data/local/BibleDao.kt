package com.example.bibleapplication.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {
    @Query("SELECT * FROM books ORDER BY position")
    fun getBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE testament = :testament ORDER BY position")
    fun getBooksByTestament(testament: String): Flow<List<BookEntity>>

    @Query("SELECT chapterCount FROM books WHERE id = :bookId")
    suspend fun getChapterCount(bookId: String): Int?

    @Query("SELECT * FROM books WHERE id = :bookId LIMIT 1")
    suspend fun getBook(bookId: String): BookEntity?

    @Query("SELECT * FROM books WHERE position = :bookPosition LIMIT 1")
    suspend fun getBookByPosition(bookPosition: Int): BookEntity?

    @Query("SELECT position, chapterCount FROM books ORDER BY position")
    suspend fun getChapterCountsByPosition(): List<BookChapterCount>

    @Query(
        "SELECT * FROM verses " +
            "WHERE bookId = :bookId AND chapter = :chapter ORDER BY verse"
    )
    fun getVersesByChapter(bookId: String, chapter: Int): Flow<List<VerseEntity>>

    @Query(
        "SELECT verses.* FROM verses " +
            "INNER JOIN verse_fts ON verses.id = verse_fts.rowid " +
            "WHERE verse_fts MATCH :query ORDER BY verses.bookId, verses.chapter, verses.verse"
    )
    fun searchVerses(query: String): Flow<List<VerseEntity>>

    @Query(
        "SELECT * FROM verses " +
            "WHERE bookId = :bookId AND chapter = :chapter AND verse = :verse LIMIT 1"
    )
    suspend fun getVerse(bookId: String, chapter: Int, verse: Int): VerseEntity?
}
