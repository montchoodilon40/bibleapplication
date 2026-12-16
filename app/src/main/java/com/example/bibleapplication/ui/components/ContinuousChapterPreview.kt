package com.example.bibleapplication.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun ContinuousChapterPreview(modifier: Modifier = Modifier) {
    val verses = buildList {
        verseTextResources.forEachIndexed { index, textResource ->
            val number = index + 1
            add(
                Verse(
                    id = number,
                    bookName = stringResource(R.string.verse_jhn_3_16_book),
                    reference = "3:$number",
                    text = stringResource(textResource),
                    translation = stringResource(R.string.translation_lsg_1910),
                    chapter = 3,
                    verse = number
                )
            )
        }
    }
    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.continuous_preview_chapter_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(verses, key = { it.verse }) { verse ->
                ContinuousVerseRow(
                    verse = verse,
                    isBookmarked = false,
                    isHighlighted = false,
                    isSelected = false,
                    onClick = {},
                    onLongClick = {},
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContinuousChapterPreviewLight() {
    BibleapplicationTheme {
        ContinuousChapterPreview()
    }
}

@Preview(showBackground = true)
@Composable
private fun ContinuousChapterPreviewDark() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        ContinuousChapterPreview()
    }
}

private val verseTextResources = listOf(
    R.string.continuous_preview_verse_1,
    R.string.continuous_preview_verse_2,
    R.string.continuous_preview_verse_3,
    R.string.continuous_preview_verse_4,
    R.string.continuous_preview_verse_5,
    R.string.continuous_preview_verse_6,
    R.string.continuous_preview_verse_7,
    R.string.continuous_preview_verse_8,
    R.string.continuous_preview_verse_9,
    R.string.continuous_preview_verse_10,
    R.string.continuous_preview_verse_11,
    R.string.continuous_preview_verse_12,
    R.string.continuous_preview_verse_13,
    R.string.continuous_preview_verse_14,
    R.string.continuous_preview_verse_15,
    R.string.continuous_preview_verse_16,
    R.string.continuous_preview_verse_17,
    R.string.continuous_preview_verse_18,
    R.string.continuous_preview_verse_19,
    R.string.continuous_preview_verse_20,
    R.string.continuous_preview_verse_21,
    R.string.continuous_preview_verse_22,
    R.string.continuous_preview_verse_23,
    R.string.continuous_preview_verse_24,
    R.string.continuous_preview_verse_25,
    R.string.continuous_preview_verse_26,
    R.string.continuous_preview_verse_27,
    R.string.continuous_preview_verse_28,
    R.string.continuous_preview_verse_29,
    R.string.continuous_preview_verse_30,
    R.string.continuous_preview_verse_31,
    R.string.continuous_preview_verse_32,
    R.string.continuous_preview_verse_33,
    R.string.continuous_preview_verse_34,
    R.string.continuous_preview_verse_35,
    R.string.continuous_preview_verse_36
)
