package com.example.bibleapplication.data.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun setTextScale(textScale: Float)
    suspend fun setReadingMode(readingMode: ReadingMode)
    suspend fun resetToDefaults()
}
