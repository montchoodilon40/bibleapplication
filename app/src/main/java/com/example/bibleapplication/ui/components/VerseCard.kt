package com.example.bibleapplication.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.model.sampleVerses
import com.example.bibleapplication.ui.atoms.VerseBodyText
import com.example.bibleapplication.ui.molecules.VerseActionsRow
import com.example.bibleapplication.ui.molecules.VerseHeaderMolecule
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun VerseCard(
    verse: Verse,
    isBookmarked: Boolean,
    onBookmarkClick: () -> Unit,
    onShareClick: () -> Unit,
    onCopyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                VerseHeaderMolecule(
                    book = stringResource(verse.bookResId),
                    reference = stringResource(verse.referenceResId),
                    translation = stringResource(verse.translationResId)
                )
                Spacer(modifier = Modifier.height(12.dp))
                VerseBodyText(text = stringResource(verse.textResId))
                Spacer(modifier = Modifier.height(12.dp))
                VerseActionsRow(
                    isBookmarked = isBookmarked,
                    onBookmarkClick = onBookmarkClick,
                    onShareClick = onShareClick,
                    onCopyClick = onCopyClick
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VerseCardPreview() {
    BibleapplicationTheme {
        VerseCard(
            verse = sampleVerses.first(),
            isBookmarked = false,
            onBookmarkClick = {},
            onShareClick = {},
            onCopyClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
