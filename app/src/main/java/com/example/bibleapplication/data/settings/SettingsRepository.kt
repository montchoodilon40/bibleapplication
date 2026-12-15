package com.example.bibleapplication.data.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun setTextScale(textScale: Float)
    suspend fun resetToDefaults()
}
