package com.example.bibleapplication.data.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE bookPosition = :bookPosition AND chapter = :chapter ORDER BY createdAt DESC")
    fun observeForChapter(bookPosition: Int, chapter: Int): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE bookPosition = :bookPosition AND chapter = :chapter AND verse = :verse")
    suspend fun delete(bookPosition: Int, chapter: Int, verse: Int)

    @Query(
        "SELECT verse FROM bookmarks " +
            "WHERE bookPosition = :bookPosition AND chapter = :chapter AND verse IN (:verses)"
    )
    suspend fun findBookmarkedVerses(
        bookPosition: Int,
        chapter: Int,
        verses: List<Int>
    ): List<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(bookmarks: List<BookmarkEntity>)

    @Query(
        "DELETE FROM bookmarks " +
            "WHERE bookPosition = :bookPosition AND chapter = :chapter AND verse IN (:verses)"
    )
    suspend fun deleteVerses(bookPosition: Int, chapter: Int, verses: List<Int>)

    @Transaction
    suspend fun toggleBookmarks(
        bookPosition: Int,
        chapter: Int,
        verses: List<Int>
    ) {
        if (verses.isEmpty()) return
        val bookmarked = findBookmarkedVerses(bookPosition, chapter, verses).toSet()
        if (bookmarked.containsAll(verses)) {
            deleteVerses(bookPosition, chapter, verses)
        } else {
            val now = System.currentTimeMillis()
            insertAll(
                verses.asSequence()
                    .filterNot { it in bookmarked }
                    .map { BookmarkEntity(bookPosition, chapter, it, now) }
                    .toList()
            )
        }
    }

    @Query("DELETE FROM bookmarks")
    suspend fun deleteAll()
}
