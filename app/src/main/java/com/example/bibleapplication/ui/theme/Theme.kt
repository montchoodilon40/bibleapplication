package com.example.bibleapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.example.bibleapplication.data.settings.ThemeMode
import androidx.compose.ui.graphics.Color

internal val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB59B),
    onPrimary = Color(0xFF5B1F06),
    primaryContainer = Color(0xFF7A3416),
    onPrimaryContainer = Color(0xFFFFDBCB),
    secondary = Color(0xFFA9C8E8),
    onSecondary = Color(0xFF0A2F4D),
    secondaryContainer = Color(0xFF284B69),
    onSecondaryContainer = Color(0xFFD7E6F4),
    tertiary = Color(0xFFD9C78F),
    onTertiary = Color(0xFF3A2F05),
    tertiaryContainer = Color(0xFF52461A),
    onTertiaryContainer = Color(0xFFF5E3A8),
    background = Color(0xFF1B1715),
    onBackground = Color(0xFFEDE0DA),
    surface = Color(0xFF1B1715),
    onSurface = Color(0xFFEDE0DA),
    surfaceVariant = Color(0xFF52443C),
    onSurfaceVariant = Color(0xFFD8C2B8),
    outline = Color(0xFFA08D84),
    outlineVariant = Color(0xFF52443C),
    surfaceContainerLow = Color(0xFF231D1A),
    surfaceContainer = Color(0xFF28211E),
    surfaceContainerHigh = Color(0xFF322B27),
    surfaceContainerHighest = Color(0xFF3D3531),
    surfaceDim = Color(0xFF141414),
    surfaceContainerLowest = Color(0xFF0F0F0F),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    inversePrimary = Color(0xFFFFB59B)
)

internal val LightColorScheme = lightColorScheme(
    primary = Color(0xFF9A4A2B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBCB),
    onPrimaryContainer = Color(0xFF3B1707),
    secondary = Color(0xFF3F6A8C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E6F4),
    onSecondaryContainer = Color(0xFF0C2A42),
    tertiary = Color(0xFF6B5E2F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF5E3A8),
    onTertiaryContainer = Color(0xFF231B00),
    background = Color(0xFFFFF9F5),
    onBackground = Color(0xFF231A15),
    surface = Color(0xFFFFF9F5),
    onSurface = Color(0xFF231A15),
    surfaceVariant = Color(0xFFF3DFD5),
    onSurfaceVariant = Color(0xFF52443C),
    outline = Color(0xFF85736B),
    outlineVariant = Color(0xFFD8C2B8),
    surfaceContainerLow = Color(0xFFFFF1EA),
    surfaceContainer = Color(0xFFFBEBE2),
    surfaceContainerHigh = Color(0xFFF6E5DC),
    surfaceContainerHighest = Color(0xFFF0DFD6),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFF9A4A2B)
)

@Composable
fun BibleapplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun BibleapplicationTheme(
    themeMode: ThemeMode,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    BibleapplicationTheme(
        darkTheme = when (themeMode) {
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        },
        dynamicColor = dynamicColor,
        content = content
    )
}