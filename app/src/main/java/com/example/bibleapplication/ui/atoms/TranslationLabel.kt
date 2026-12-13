package com.example.bibleapplication.ui.atoms

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.R

@Composable
fun TranslationLabel(translation: String, modifier: Modifier = Modifier) {
    Text(
        text = translation,
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview(showBackground = true)
@Composable
private fun TranslationLabelPreview() {
    TranslationLabel(translation = stringResource(R.string.verse_jer_7_7_translation))
}
