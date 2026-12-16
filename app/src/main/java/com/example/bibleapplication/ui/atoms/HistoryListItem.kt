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
import com.example.bibleapplication.ui.time.RelativeTimeFormatter
import com.example.bibleapplication.ui.time.RelativeTimeLabel

@Composable
fun HistoryListItem(
    item: HistoryItem,
    onClick: (HistoryItem) -> Unit,
    onRemove: (HistoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val relativeTime = relativeTimeText(item.openedAt)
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

@Composable
fun relativeTimeText(openedAtMillis: Long): String {
    val relative = RelativeTimeFormatter.format(openedAtMillis, System.currentTimeMillis())
    return when (relative.label) {
        RelativeTimeLabel.JustNow -> stringResource(R.string.just_now)
        RelativeTimeLabel.Minutes -> if (relative.amount == 1L) {
            stringResource(R.string.relative_one_minute)
        } else {
            stringResource(R.string.relative_minutes, relative.amount)
        }
        RelativeTimeLabel.Hours -> if (relative.amount == 1L) {
            stringResource(R.string.relative_one_hour)
        } else {
            stringResource(R.string.relative_hours, relative.amount)
        }
        RelativeTimeLabel.Days -> if (relative.amount == 1L) {
            stringResource(R.string.relative_one_day)
        } else {
            stringResource(R.string.relative_days, relative.amount)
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
