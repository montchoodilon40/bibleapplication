package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.R
import com.example.bibleapplication.model.HistoryItem
import com.example.bibleapplication.ui.components.HistoryList
import com.example.bibleapplication.ui.state.HistoryUiState
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onBackClick: () -> Unit,
    onClearAll: () -> Unit,
    onItemClick: (HistoryItem) -> Unit,
    onRemove: (HistoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.history_title)) },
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
                        Text(stringResource(R.string.clear_history))
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (state) {
                HistoryUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
                HistoryUiState.Empty -> Text(
                    text = stringResource(R.string.history_empty),
                    modifier = Modifier.align(Alignment.Center)
                )
                is HistoryUiState.Error -> Text(
                    text = stringResource(state.messageResId),
                    modifier = Modifier.align(Alignment.Center)
                )
                is HistoryUiState.Success -> HistoryList(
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
private fun HistoryScreenSuccessPreview() {
    BibleapplicationTheme {
        HistoryScreen(
            HistoryUiState.Success(listOf(HistoryItem(43, 3, "Jean", System.currentTimeMillis()))),
            {}, {}, {}, {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryScreenEmptyPreview() {
    BibleapplicationTheme {
        HistoryScreen(HistoryUiState.Empty, {}, {}, {}, {})
    }
}
