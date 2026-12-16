package com.example.bibleapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bibleapplication.R
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun ContinuousVerseRow(
    verse: Verse,
    isBookmarked: Boolean,
    isHighlighted: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hapticFeedback = LocalHapticFeedback.current
    val stateDescriptions = buildList {
        if (isSelected) add(stringResource(R.string.selection_state_selected))
        if (isBookmarked) add(stringResource(R.string.selection_state_favorite))
    }
    val containerColor = when {
        isSelected -> MaterialTheme.colorScheme.secondaryContainer
        isHighlighted -> MaterialTheme.colorScheme.primaryContainer
        else -> Color.Transparent
    }
    val favoriteColor = MaterialTheme.colorScheme.primary
    val accessibilityDescription = stringResource(
        R.string.continuous_verse_accessibility,
        verse.verse,
        verse.text
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(containerColor, RoundedCornerShape(8.dp))
            .testTag("continuous-verse-${verse.verse}")
            .then(
                if (isHighlighted) {
                    Modifier.testTag("continuous-highlighted-verse-${verse.verse}")
                } else {
                    Modifier
                }
            )
            .drawBehind {
                if (isBookmarked) {
                    val strokeWidth = 2.dp.toPx()
                    drawLine(
                        color = favoriteColor,
                        start = androidx.compose.ui.geometry.Offset(strokeWidth / 2f, 0f),
                        end = androidx.compose.ui.geometry.Offset(strokeWidth / 2f, size.height),
                        strokeWidth = strokeWidth
                    )
                }
            }
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityDescription
                selected = isSelected
                if (stateDescriptions.isNotEmpty()) {
                    stateDescription = stateDescriptions.joinToString(", ")
                }
            }
            .combinedClickable(
                onClick = onClick,
                onLongClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                }
            )
            .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp)
    ) {
        Text(
            text = buildAnnotatedString {
                pushStyle(
                    SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        baselineShift = BaselineShift.Superscript
                    )
                )
                append(verse.verse.toString())
                pop()
                append(" ")
                append(verse.text)
            },
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ContinuousVerseNormalPreview() {
    BibleapplicationTheme {
        ContinuousVerseRow(previewVerse(), false, false, false, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ContinuousVerseFavoritePreview() {
    BibleapplicationTheme {
        ContinuousVerseRow(previewVerse(), true, false, false, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ContinuousVerseHighlightedPreview() {
    BibleapplicationTheme {
        ContinuousVerseRow(previewVerse(), false, true, false, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ContinuousVerseSelectedPreview() {
    BibleapplicationTheme {
        ContinuousVerseRow(previewVerse(), true, false, true, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ContinuousVerseNormalDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        ContinuousVerseRow(previewVerse(), false, false, false, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ContinuousVerseFavoriteDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        ContinuousVerseRow(previewVerse(), true, false, false, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ContinuousVerseHighlightedDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        ContinuousVerseRow(previewVerse(), false, true, false, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun ContinuousVerseSelectedDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        ContinuousVerseRow(previewVerse(), true, false, true, {}, {})
    }
}

@Composable
private fun previewVerse() = Verse(
    id = 316,
    bookName = stringResource(R.string.verse_jhn_3_16_book),
    reference = stringResource(R.string.verse_jhn_3_16_reference),
    text = stringResource(R.string.settings_preview_text),
    translation = stringResource(R.string.translation_lsg_1910)
)
