package com.example.bibleapplication

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bibleapplication.data.user.HistoryEntity
import com.example.bibleapplication.data.user.UserDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserDatabaseInstrumentedTest {
    private lateinit var database: UserDatabase

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, UserDatabase::class.java).build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun bookmarkInsertObserveDeleteAndDeleteAll() = runBlocking {
        val dao = database.bookmarkDao()
        dao.insert(com.example.bibleapplication.data.user.BookmarkEntity(43, 3, 16, 100))
        assertEquals(1, dao.observeAll().first().size)

        dao.delete(43, 3, 16)
        assertTrue(dao.observeAll().first().isEmpty())

        dao.insert(com.example.bibleapplication.data.user.BookmarkEntity(43, 3, 16, 100))
        dao.deleteAll()
        assertTrue(dao.observeAll().first().isEmpty())
    }

    @Test
    fun historyUpsertUpdatesDateAndPurgeKeepsOneHundred() = runBlocking {
        val dao = database.historyDao()
        dao.upsert(HistoryEntity(43, 3, 100))
        dao.upsert(HistoryEntity(43, 3, 200))
        assertEquals(200, dao.observeRecent(10).first().single().openedAt)

        repeat(105) { index ->
            dao.upsert(HistoryEntity(index + 1, 1, index.toLong()))
        }
        dao.purgeToMostRecent100()
        assertEquals(100, dao.observeRecent(200).first().size)
    }
}
