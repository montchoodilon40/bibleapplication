package com.example.bibleapplication.ui.atoms

import android.text.format.DateUtils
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
import com.example.bibleapplication.model.HistoryItem
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun HistoryListItem(
    item: HistoryItem,
    onClick: (HistoryItem) -> Unit,
    onRemove: (HistoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val elapsed = System.currentTimeMillis() - item.openedAt
    val relativeTime = if (elapsed >= 0 && elapsed < DateUtils.MINUTE_IN_MILLIS) {
        stringResource(R.string.just_now)
    } else {
        DateUtils.getRelativeTimeSpanString(
            item.openedAt,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(item) }
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "${item.bookName} ${item.chapter}")
            Text(text = relativeTime)
        }
        IconButton(onClick = { onRemove(item) }) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.remove_history_item)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryListItemPreview() {
    BibleapplicationTheme {
        HistoryListItem(
            item = HistoryItem(43, 3, "Jean", System.currentTimeMillis()),
            onClick = {},
            onRemove = {}
        )
    }
}
