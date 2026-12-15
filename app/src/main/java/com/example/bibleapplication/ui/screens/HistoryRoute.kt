package com.example.bibleapplication.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibleapplication.BibleApplication
import com.example.bibleapplication.R
import com.example.bibleapplication.model.HistoryItem
import com.example.bibleapplication.ui.components.ClearConfirmationDialog
import com.example.bibleapplication.ui.viewmodel.HistoryViewModel

@Composable
fun HistoryRoute(
    onBackClick: () -> Unit,
    onHistoryClick: (HistoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val application = LocalContext.current.applicationContext as BibleApplication
    val viewModel: HistoryViewModel = viewModel(
        factory = application.appContainer.historyViewModelFactory
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        ClearConfirmationDialog(
            title = stringResource(R.string.clear_history_confirmation),
            confirmLabel = stringResource(R.string.confirm),
            cancelLabel = stringResource(R.string.cancel),
            onConfirm = {
                viewModel.clearAll()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false }
        )
    }

    HistoryScreen(
        state = state,
        onBackClick = onBackClick,
        onClearAll = { showClearDialog = true },
        onItemClick = onHistoryClick,
        onRemove = viewModel::remove,
        modifier = modifier
    )
}
