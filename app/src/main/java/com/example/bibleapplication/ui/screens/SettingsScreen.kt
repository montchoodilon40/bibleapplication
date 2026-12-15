package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.data.settings.AppSettings
import com.example.bibleapplication.data.settings.ThemeMode
import com.example.bibleapplication.ui.components.BibleTopBar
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
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text(stringResource(R.string.theme_label))
            ThemeSelector(settings.themeMode, onThemeChanged)
            Text(
                text = stringResource(R.string.text_size_label),
                modifier = Modifier.padding(top = 24.dp)
            )
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalDensity provides
                    androidx.compose.ui.unit.Density(
                        androidx.compose.ui.platform.LocalDensity.current.density,
                        androidx.compose.ui.platform.LocalDensity.current.fontScale * settings.textScale
                    )
            ) {
                TextScaleSlider(settings.textScale, onScaleChanged)
            }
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
        SettingsScreen(AppSettings(themeMode = ThemeMode.DARK), {}, {}, {}, {})
    }
}
