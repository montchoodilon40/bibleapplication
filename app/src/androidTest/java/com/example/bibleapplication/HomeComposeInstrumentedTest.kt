package com.example.bibleapplication

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeComposeInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeShowsDailyVerseAndNavigateToBooksAndBack() {
        composeRule.onNodeWithText(
            composeRule.activity.getString(R.string.app_title)
        ).assertIsDisplayed()
        composeRule.onNodeWithText(
            composeRule.activity.getString(R.string.daily_verse_title)
        ).assertIsDisplayed()

        composeRule.onNodeWithContentDescription(
            composeRule.activity.getString(R.string.open_menu)
        ).performClick()
        composeRule.onNodeWithText(
            composeRule.activity.getString(R.string.drawer_books)
        ).performClick()
        composeRule.onNodeWithContentDescription(
            composeRule.activity.getString(R.string.navigate_back)
        ).performClick()
        composeRule.onNodeWithText(
            composeRule.activity.getString(R.string.app_title)
        ).assertIsDisplayed()
    }
}
