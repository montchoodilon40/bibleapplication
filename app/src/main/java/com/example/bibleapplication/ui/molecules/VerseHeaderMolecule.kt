package com.example.bibleapplication.ui.molecules

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.ui.atoms.BookTitleText
import com.example.bibleapplication.ui.atoms.TranslationLabel
import com.example.bibleapplication.ui.atoms.VerseReferenceBadge

@Composable
fun VerseHeaderMolecule(
    book: String,
    reference: String,
    translation: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            BookTitleText(book = book)
            TranslationLabel(translation = translation)
        }
        Spacer(modifier = Modifier.width(8.dp))
        VerseReferenceBadge(reference = reference)
    }
}

@Preview(showBackground = true)
@Composable
private fun VerseHeaderMoleculePreview() {
    MaterialTheme {
        VerseHeaderMolecule(
            book = stringResource(R.string.verse_jer_7_7_book),
            reference = stringResource(R.string.verse_jer_7_7_reference),
            translation = stringResource(R.string.verse_jer_7_7_translation),
            modifier = Modifier.padding(8.dp)
        )
    }
}
