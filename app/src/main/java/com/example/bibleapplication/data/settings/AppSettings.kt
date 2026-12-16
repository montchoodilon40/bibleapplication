package com.example.bibleapplication.data.settings

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val textScale: Float = 1.0f,
    val readingMode: ReadingMode = ReadingMode.CARDS
) {
    companion object {
        val allowedTextScales = listOf(0.85f, 1.0f, 1.15f, 1.3f, 1.5f)

        fun normalizeTextScale(value: Float): Float =
            allowedTextScales.minByOrNull { kotlin.math.abs(it - value) } ?: 1.0f
    }
}
