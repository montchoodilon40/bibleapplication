package com.example.bibleapplication.data.local

import androidx.room.Dao
import androidx.room.Query
import com.example.bibleapplication.model.SearchResult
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
        "SELECT verses.id, books.id AS bookId, books.name AS bookName, " +
            "books.position AS bookPosition, verses.chapter, verses.verse, verses.text " +
            "FROM verse_fts " +
            "INNER JOIN verses ON verses.id = verse_fts.rowid " +
            "INNER JOIN books ON books.id = verses.bookId " +
            "WHERE verse_fts MATCH :ftsQuery " +
            "ORDER BY books.position, verses.chapter, verses.verse LIMIT :limit"
    )
    fun searchVerses(ftsQuery: String, limit: Int): Flow<List<SearchResult>>

    @Query(
        "SELECT COUNT(*) FROM verse_fts " +
            "WHERE verse_fts MATCH :ftsQuery"
    )
    suspend fun countSearch(ftsQuery: String): Int

    @Query(
        "SELECT * FROM verses " +
            "WHERE bookId = :bookId AND chapter = :chapter AND verse = :verse LIMIT 1"
    )
    suspend fun getVerse(bookId: String, chapter: Int, verse: Int): VerseEntity?
}
