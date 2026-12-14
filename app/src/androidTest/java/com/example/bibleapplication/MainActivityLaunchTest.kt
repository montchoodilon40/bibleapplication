package com.example.bibleapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals

@RunWith(AndroidJUnit4::class)
class MainActivityLaunchTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchShowsGenesisChapterOne() {
        val repository = (composeRule.activity.application as BibleApplication)
            .appContainer.bibleRepository
        val chapterVerses = runBlocking {
            repository.getVersesByChapter("GEN", 1).first()
        }
        assertEquals(31, chapterVerses.size)
        val firstVerse = chapterVerses.first()
        val expectedTitle = composeRule.activity.getString(
            R.string.reading_title_format,
            firstVerse.bookName,
            "1"
        )

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText(expectedTitle).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(expectedTitle).assertIsDisplayed()
        composeRule.onNodeWithText(firstVerse.reference).assertIsDisplayed()
        composeRule.onNodeWithText(firstVerse.text).assertIsDisplayed()
    }
}
