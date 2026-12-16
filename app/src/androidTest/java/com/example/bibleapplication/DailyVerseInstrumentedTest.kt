package com.example.bibleapplication

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bibleapplication.data.local.BibleDatabase
import com.example.bibleapplication.ui.home.DailyVerseRefs
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DailyVerseInstrumentedTest {
    @Test
    fun everyDailyVerseExistsInBundledDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = BibleDatabase.create(context)
        val dao = database.bibleDao()
        runBlocking {
            DailyVerseRefs.refs.forEach { ref ->
                val book = dao.getBookByPosition(ref.bookPosition)
                    ?: error("Missing book at position ${ref.bookPosition}")
                val verse = dao.getVerse(book.id, ref.chapter, ref.verse)
                assertTrue(
                    "Missing $ref",
                    verse != null
                )
                val text = verse?.text?.trim().orEmpty()
                assertTrue(
                    "Daily verse is too short: $ref",
                    text.length >= 20
                )
                val titleKeywords = listOf(
                    "Au chef des chantres",
                    "Cantique des degrés",
                    "Psaume de David",
                    "Cantique de David",
                    "Cantique"
                )
                assertTrue(
                    "Daily verse appears to be a Psalm title: $ref",
                    titleKeywords.none { text.startsWith(it, ignoreCase = true) }
                )
            }
        }
        database.close()
    }
}
