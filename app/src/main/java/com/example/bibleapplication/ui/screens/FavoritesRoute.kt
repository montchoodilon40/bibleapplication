package com.example.bibleapplication.ui.screens

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibleapplication.BibleApplication
import com.example.bibleapplication.R
import com.example.bibleapplication.model.FavoriteItem
import com.example.bibleapplication.ui.components.ClearConfirmationDialog
import com.example.bibleapplication.ui.viewmodel.FavoritesViewModel
import kotlinx.coroutines.launch

@Composable
fun FavoritesRoute(
    onBackClick: () -> Unit,
    onFavoriteClick: (FavoriteItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val application = LocalContext.current.applicationContext as BibleApplication
    val viewModel: FavoritesViewModel = viewModel(
        factory = application.appContainer.favoritesViewModelFactory
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        ClearConfirmationDialog(
            title = stringResource(R.string.clear_favorites_confirmation),
            confirmLabel = stringResource(R.string.confirm),
            cancelLabel = stringResource(R.string.cancel),
            onConfirm = {
                viewModel.clearAll()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false }
        )
    }

    FavoritesScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onClearAll = { showClearDialog = true },
        onItemClick = onFavoriteClick,
        onRemove = { item ->
            viewModel.remove(item)
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = application.getString(R.string.bookmark_removed),
                    actionLabel = application.getString(R.string.undo)
                )
                if (result == SnackbarResult.ActionPerformed) viewModel.restore(item)
            }
        },
        modifier = modifier
    )
}
