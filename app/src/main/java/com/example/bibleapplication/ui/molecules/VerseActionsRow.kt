package com.example.bibleapplication.ui.molecules

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.ui.atoms.ActionIconAtom

@Composable
fun VerseActionsRow(
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
    onShareClick: () -> Unit,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionIconAtom(
            icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
            contentDescription = stringResource(R.string.action_favorite),
            onClick = onBookmarkClick
        )
        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = onShareClick) {
            Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = stringResource(R.string.action_share)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = stringResource(R.string.action_share))
        }
        TextButton(onClick = onCopyClick) {
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = stringResource(R.string.action_copy)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = stringResource(R.string.action_copy))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VerseActionsRowPreview() {
    MaterialTheme {
        VerseActionsRow(
            isBookmarked = false,
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {}
        )
    }
}
