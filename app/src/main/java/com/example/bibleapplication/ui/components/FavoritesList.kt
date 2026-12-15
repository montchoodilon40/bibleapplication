package com.example.bibleapplication.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.model.FavoriteItem
import com.example.bibleapplication.ui.atoms.FavoriteListItem
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun FavoritesList(
    items: List<FavoriteItem>,
    onItemClick: (FavoriteItem) -> Unit,
    onRemove: (FavoriteItem) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(
            items = items,
            key = { "${it.bookPosition}-${it.chapter}-${it.verse}" }
        ) { item ->
            FavoriteListItem(
                item = item,
                onClick = onItemClick,
                onRemove = onRemove
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesListPreview() {
    BibleapplicationTheme {
        FavoritesList(
            items = listOf(FavoriteItem(43, 3, 16, "Jean 3:16", "Texte")),
            onItemClick = {},
            onRemove = {}
        )
    }
}
