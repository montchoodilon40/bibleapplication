package com.example.bibleapplication

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.bibleapplication.data.settings.AppSettings
import com.example.bibleapplication.data.settings.SettingsRepositoryImpl
import com.example.bibleapplication.data.settings.ThemeMode
import com.example.bibleapplication.ui.screens.SettingsScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsInstrumentedTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun dataStoreWritesAndReReadsSettings() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = SettingsRepositoryImpl(context)
        repository.setThemeMode(ThemeMode.DARK)
        repository.setTextScale(1.5f)

        val settings = repository.observeSettings().first()
        assertEquals(ThemeMode.DARK, settings.themeMode)
        assertEquals(1.5f, settings.textScale)
    }

    @Test
    fun settingsScreenDarkChoiceIsClickable() {
        composeRule.setContent {
            SettingsScreen(
                settings = AppSettings(),
                onBackClick = {},
                onThemeChanged = {},
                onScaleChanged = {},
                onReset = {}
            )
        }
        composeRule.onNodeWithText("Sombre").performClick()
    }
}
