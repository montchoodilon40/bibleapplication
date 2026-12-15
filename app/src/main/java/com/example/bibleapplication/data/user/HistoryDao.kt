package com.example.bibleapplication.data.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(history: HistoryEntity)

    @Query("SELECT * FROM history ORDER BY openedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<HistoryEntity>>

    @Query("DELETE FROM history WHERE bookPosition = :bookPosition AND chapter = :chapter")
    suspend fun delete(bookPosition: Int, chapter: Int)

    @Query("DELETE FROM history")
    suspend fun clear()

    @Query(
        "DELETE FROM history WHERE (bookPosition || ':' || chapter) NOT IN " +
            "(SELECT bookPosition || ':' || chapter FROM history ORDER BY openedAt DESC LIMIT 100)"
    )
    suspend fun purgeToMostRecent100()
}
