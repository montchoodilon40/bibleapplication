package com.example.bibleapplication.data.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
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

    @Query("DELETE FROM bookmarks")
    suspend fun deleteAll()
}
