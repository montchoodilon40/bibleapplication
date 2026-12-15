package com.example.bibleapplication.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "app_settings")

class SettingsRepositoryImpl(context: Context) : SettingsRepository {
    private val dataStore = context.applicationContext.settingsDataStore

    override fun observeSettings(): Flow<AppSettings> =
        dataStore.data
            .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
            .map { preferences ->
                val theme = preferences[THEME_MODE]?.let { value ->
                    runCatching { ThemeMode.valueOf(value) }.getOrDefault(ThemeMode.SYSTEM)
                } ?: ThemeMode.SYSTEM
                val scale = AppSettings.normalizeTextScale(
                    preferences[TEXT_SCALE] ?: 1.0f
                )
                AppSettings(theme, scale)
            }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[THEME_MODE] = themeMode.name
        }
    }

    override suspend fun setTextScale(textScale: Float) {
        dataStore.edit { preferences ->
            preferences[TEXT_SCALE] = AppSettings.normalizeTextScale(textScale)
        }
    }

    override suspend fun resetToDefaults() {
        dataStore.edit { preferences ->
            preferences[THEME_MODE] = ThemeMode.SYSTEM.name
            preferences[TEXT_SCALE] = 1.0f
        }
    }

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val TEXT_SCALE = floatPreferencesKey("text_scale")
    }
}
