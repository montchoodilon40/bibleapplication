package com.example.bibleapplication.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.model.HistoryItem
import com.example.bibleapplication.ui.atoms.HistoryListItem
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun HistoryList(
    items: List<HistoryItem>,
    onItemClick: (HistoryItem) -> Unit,
    onRemove: (HistoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(
            items = items,
            key = { "${it.bookPosition}-${it.chapter}" }
        ) { item ->
            HistoryListItem(
                item = item,
                onClick = onItemClick,
                onRemove = onRemove
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryListPreview() {
    BibleapplicationTheme {
        HistoryList(
            items = listOf(HistoryItem(43, 3, "Jean", System.currentTimeMillis())),
            onItemClick = {},
            onRemove = {}
        )
    }
}
