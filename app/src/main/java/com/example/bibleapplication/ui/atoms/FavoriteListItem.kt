package com.example.bibleapplication.ui.atoms

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.model.FavoriteItem
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun FavoriteListItem(
    item: FavoriteItem,
    onClick: (FavoriteItem) -> Unit,
    onRemove: (FavoriteItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(item) }
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = item.reference)
            Text(text = item.text)
        }
        IconButton(onClick = { onRemove(item) }) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.remove_favorite)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoriteListItemPreview() {
    BibleapplicationTheme {
        FavoriteListItem(
            item = FavoriteItem(43, 3, 16, "Jean 3:16", "Car Dieu a tant aimé le monde."),
            onClick = {},
            onRemove = {}
        )
    }
}
