package com.example.bibleapplication.data.settings

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsRepository(
    initial: AppSettings = AppSettings()
) : SettingsRepository {
    val settings = MutableStateFlow(initial)

    override fun observeSettings(): Flow<AppSettings> = settings

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        settings.value = settings.value.copy(themeMode = themeMode)
    }

    override suspend fun setTextScale(textScale: Float) {
        settings.value = settings.value.copy(
            textScale = AppSettings.normalizeTextScale(textScale)
        )
    }

    override suspend fun setReadingMode(readingMode: ReadingMode) {
        settings.value = settings.value.copy(readingMode = readingMode)
    }

    override suspend fun resetToDefaults() {
        settings.value = AppSettings()
    }
}
