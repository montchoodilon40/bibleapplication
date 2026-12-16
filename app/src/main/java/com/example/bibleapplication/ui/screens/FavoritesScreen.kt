package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.bibleapplication.ui.components.BibleTopBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.R
import com.example.bibleapplication.model.FavoriteItem
import com.example.bibleapplication.ui.components.FavoritesList
import com.example.bibleapplication.ui.state.FavoritesUiState
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    state: FavoritesUiState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onClearAll: () -> Unit,
    onItemClick: (FavoriteItem) -> Unit,
    onRemove: (FavoriteItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            BibleTopBar(
                title = { Text(stringResource(R.string.favorites_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back)
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onClearAll) {
                        Text(stringResource(R.string.clear_favorites))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state) {
                FavoritesUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
                FavoritesUiState.Empty -> Text(
                    text = stringResource(R.string.favorites_empty),
                    modifier = Modifier.align(Alignment.Center)
                )
                is FavoritesUiState.Error -> Text(
                    text = stringResource(state.messageResId),
                    modifier = Modifier.align(Alignment.Center)
                )
                is FavoritesUiState.Success -> FavoritesList(
                    items = state.items,
                    onItemClick = onItemClick,
                    onRemove = onRemove
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenSuccessPreview() {
    BibleapplicationTheme {
        FavoritesScreen(
            FavoritesUiState.Success(listOf(FavoriteItem(43, 3, 16, "Jean 3:16", "Texte"))),
            SnackbarHostState(),
            {}, {}, {}, {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenEmptyPreview() {
    BibleapplicationTheme {
        FavoritesScreen(FavoritesUiState.Empty, SnackbarHostState(), {}, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        FavoritesScreen(
            FavoritesUiState.Success(
                listOf(FavoriteItem(43, 3, 16, "Jean 3:16", "Car Dieu a tant aimé le monde."))
            ),
            SnackbarHostState(),
            {}, {}, {}, {}
        )
    }
}
