package com.example.bibleapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityLaunchTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun navigationBooksPsalmsChapter23() {
        composeRule.onNodeWithText(
            composeRule.activity.getString(R.string.app_title)
        ).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(
            composeRule.activity.getString(R.string.open_menu)
        ).performClick()
        composeRule.onNodeWithText(
            composeRule.activity.getString(R.string.drawer_books)
        ).performClick()

        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("Psaumes"))
        composeRule.onNodeWithText("Psaumes").performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Psaumes").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("23").performClick()

        val verseText = runBlocking {
            (composeRule.activity.application as BibleApplication)
                .appContainer.bibleRepository
                .getVersesByChapter("PSA", 23).first()
                .first().text
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText(verseText).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(verseText).assertIsDisplayed()
    }

    @Test
    fun navigationGenesis50ThenNextShowsExodusOne() {
        composeRule.onNodeWithText(
            composeRule.activity.getString(R.string.app_title)
        ).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(
            composeRule.activity.getString(R.string.open_menu)
        ).performClick()
        composeRule.onNodeWithText(
            composeRule.activity.getString(R.string.drawer_books)
        ).performClick()

        composeRule.onNode(hasScrollAction())
            .performScrollToNode(hasText("Genèse"))
        composeRule.onNodeWithText("Genèse").performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("50").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("50").performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText("Exode").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(
            composeRule.activity.getString(
                R.string.chapter_navigation_label,
                "Exode",
                1
            )
        ).performClick()

        val exodusTitle = composeRule.activity.getString(
            R.string.reading_title_format,
            "Exode",
            "1"
        )
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithText(exodusTitle).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(exodusTitle).assertIsDisplayed()
    }

    @Test
    fun searchingFilsUniqueShowsJohn316AndOpensItsVerse() {
        composeRule.onNodeWithContentDescription(
            composeRule.activity.getString(R.string.open_search)
        ).performClick()
        composeRule.onNodeWithText(
            composeRule.activity.getString(R.string.search_hint)
        ).performTextInput("Fils unique")

        val resultReference = composeRule.activity.getString(
            R.string.search_result_reference_format,
            "Jean",
            3,
            16
        )
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText(resultReference).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(resultReference).performClick()

        val verseText = composeRule.activity.getString(R.string.verse_jhn_3_16_text)
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText(verseText).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(verseText).assertIsDisplayed()
    }

    @Test
    fun directReferenceSearchOpensTheRequestedVerse() {
        composeRule.onNodeWithContentDescription(
            composeRule.activity.getString(R.string.open_search)
        ).performClick()
        composeRule.onNodeWithText(
            composeRule.activity.getString(R.string.search_hint)
        ).performTextInput("Jean 3:16")

        val openReference = composeRule.activity.getString(
            R.string.search_open_verse_format,
            "Jean",
            3,
            16
        )
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText(openReference).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(openReference).performClick()

        val verseText = composeRule.activity.getString(R.string.verse_jhn_3_16_text)
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText(verseText).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(verseText).assertIsDisplayed()
    }
}
