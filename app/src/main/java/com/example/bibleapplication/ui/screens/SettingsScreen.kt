package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.data.settings.AppSettings
import com.example.bibleapplication.data.settings.ReadingMode
import com.example.bibleapplication.data.settings.ThemeMode
import com.example.bibleapplication.ui.components.BibleTopBar
import com.example.bibleapplication.ui.molecules.ReadingModeSelector
import com.example.bibleapplication.ui.molecules.TextScaleSlider
import com.example.bibleapplication.ui.molecules.ThemeSelector
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBackClick: () -> Unit,
    onThemeChanged: (ThemeMode) -> Unit,
    onScaleChanged: (Float) -> Unit,
    onReset: () -> Unit,
    onReadingModeChanged: (ReadingMode) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BibleTopBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.navigate_back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(stringResource(R.string.theme_label))
            ThemeSelector(settings.themeMode, onThemeChanged)
            Text(
                text = stringResource(R.string.reading_mode_label),
                modifier = Modifier.padding(top = 24.dp)
            )
            ReadingModeSelector(settings.readingMode, onReadingModeChanged)
            Text(
                text = stringResource(R.string.reading_mode_preview_label),
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
            )
            val density = LocalDensity.current
            androidx.compose.runtime.CompositionLocalProvider(
                LocalDensity provides Density(density.density, density.fontScale * settings.textScale)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Text(
                        text = stringResource(
                            if (settings.readingMode == ReadingMode.CONTINUOUS) {
                                R.string.reading_preview_continuous
                            } else {
                                R.string.settings_preview_text
                            }
                        ),
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            Text(
                text = stringResource(R.string.text_size_label),
                modifier = Modifier.padding(top = 24.dp)
            )
            TextScaleSlider(settings.textScale, onScaleChanged)
            TextButton(onClick = onReset) {
                Text(stringResource(R.string.reset_settings))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    BibleapplicationTheme {
        SettingsScreen(AppSettings(), {}, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        SettingsScreen(
            AppSettings(themeMode = ThemeMode.DARK, readingMode = ReadingMode.CONTINUOUS),
            {}, {}, {}, {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenContinuousPreview() {
    BibleapplicationTheme {
        SettingsScreen(AppSettings(readingMode = ReadingMode.CONTINUOUS), {}, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenDarkCardsPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        SettingsScreen(
            AppSettings(themeMode = ThemeMode.DARK, readingMode = ReadingMode.CARDS),
            {}, {}, {}, {}
        )
    }
}
