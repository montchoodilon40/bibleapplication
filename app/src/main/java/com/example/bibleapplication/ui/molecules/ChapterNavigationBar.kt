package com.example.bibleapplication.ui.molecules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.ui.navigation.ChapterRef
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun ChapterNavigationBar(
    previous: ChapterRef?,
    previousBookName: String?,
    next: ChapterRef?,
    nextBookName: String?,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        OutlinedButton(
            onClick = onPreviousClick,
            enabled = previous != null,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (previous == null) {
                    stringResource(R.string.previous_chapter)
                } else {
                    stringResource(
                        R.string.chapter_navigation_label,
                        previousBookName ?: "",
                        previous.chapter
                    )
                }
            )
        }

        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(12.dp))

        Button(
            onClick = onNextClick,
            enabled = next != null,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = if (next == null) {
                    stringResource(R.string.next_chapter)
                } else {
                    stringResource(
                        R.string.chapter_navigation_label,
                        nextBookName ?: "",
                        next.chapter
                    )
                }
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChapterNavigationBarMiddlePreview() {
    BibleapplicationTheme {
        ChapterNavigationBar(
            previous = ChapterRef(19, 22),
            previousBookName = "Psaumes",
            next = ChapterRef(19, 24),
            nextBookName = "Psaumes",
            onPreviousClick = {},
            onNextClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChapterNavigationBarFirstPreview() {
    BibleapplicationTheme {
        ChapterNavigationBar(
            previous = null,
            previousBookName = null,
            next = ChapterRef(1, 2),
            nextBookName = "Genèse",
            onPreviousClick = {},
            onNextClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChapterNavigationBarLastPreview() {
    BibleapplicationTheme {
        ChapterNavigationBar(
            previous = ChapterRef(66, 21),
            previousBookName = "Apocalypse",
            next = null,
            nextBookName = null,
            onPreviousClick = {},
            onNextClick = {}
        )
    }
}
