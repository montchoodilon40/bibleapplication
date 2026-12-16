package com.example.bibleapplication.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibleapplication.BibleApplication
import com.example.bibleapplication.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val application = LocalContext.current.applicationContext as BibleApplication
    val viewModel: SettingsViewModel = viewModel(
        factory = application.appContainer.settingsViewModelFactory
    )
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    SettingsScreen(
        settings = settings,
        onBackClick = onBackClick,
        onThemeChanged = viewModel::setThemeMode,
        onScaleChanged = viewModel::setTextScale,
        onReset = viewModel::reset,
        onReadingModeChanged = viewModel::setReadingMode,
        modifier = modifier
    )
}
