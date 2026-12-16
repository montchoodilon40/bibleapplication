package com.example.bibleapplication.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.R
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun SelectionTopBar(
    selectedCount: Int,
    onClose: () -> Unit,
    onFavorite: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    BibleTopBar(
        modifier = modifier,
        title = {
            Text(
                pluralStringResource(
                    R.plurals.selected_verses_count,
                    selectedCount,
                    selectedCount
                )
            )
        },
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.close_selection)
                )
            }
        },
        actions = {
            IconButton(onClick = onFavorite) {
                Icon(
                    imageVector = Icons.Default.BookmarkAdd,
                    contentDescription = stringResource(R.string.action_favorite)
                )
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = stringResource(R.string.action_copy)
                )
            }
            IconButton(onClick = onShare) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = stringResource(R.string.action_share)
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun SelectionTopBarPreview() {
    BibleapplicationTheme {
        SelectionTopBar(2, {}, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectionTopBarDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        SelectionTopBar(2, {}, {}, {}, {})
    }
}
