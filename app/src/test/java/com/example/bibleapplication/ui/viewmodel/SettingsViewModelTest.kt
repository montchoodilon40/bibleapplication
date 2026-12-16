package com.example.bibleapplication.ui.viewmodel

import com.example.bibleapplication.data.settings.AppSettings
import com.example.bibleapplication.data.settings.FakeSettingsRepository
import com.example.bibleapplication.data.settings.ReadingMode
import com.example.bibleapplication.data.settings.ThemeMode
import com.example.bibleapplication.data.settings.readingModeFromStoredValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun changesThemeScaleAndReset() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)
        advanceUntilIdle()

        viewModel.setThemeMode(ThemeMode.DARK)
        advanceUntilIdle()
        viewModel.setTextScale(1.3f)
        advanceUntilIdle()
        viewModel.setReadingMode(ReadingMode.CONTINUOUS)
        advanceUntilIdle()
        assertEquals(ThemeMode.DARK, viewModel.settings.value.themeMode)
        assertEquals(1.3f, viewModel.settings.value.textScale)
        assertEquals(ReadingMode.CONTINUOUS, viewModel.settings.value.readingMode)

        viewModel.reset()
        advanceUntilIdle()
        assertEquals(AppSettings(), viewModel.settings.value)
    }

    @Test
    fun readingModeDefaultsToCards() {
        assertEquals(ReadingMode.CARDS, AppSettings().readingMode)
        assertEquals(ReadingMode.CARDS, readingModeFromStoredValue(null))
    }

    @Test
    fun unknownStoredReadingModeFallsBackToCards() {
        assertEquals(ReadingMode.CARDS, readingModeFromStoredValue("FUTURE_MODE"))
    }

    @Test
    fun invalidScaleNormalizesToNearestAllowedValue() {
        assertEquals(1.0f, AppSettings.normalizeTextScale(0.95f))
        assertEquals(1.5f, AppSettings.normalizeTextScale(1.49f))
        assertEquals(0.85f, AppSettings.normalizeTextScale(0.0f))
    }

    class MainDispatcherRule : TestWatcher() {
        override fun starting(description: Description) {
            Dispatchers.setMain(StandardTestDispatcher())
        }
        override fun finished(description: Description) {
            Dispatchers.resetMain()
        }
    }
}
