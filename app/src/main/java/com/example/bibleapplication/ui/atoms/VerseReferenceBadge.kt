package com.example.bibleapplication.ui.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R

@Composable
fun VerseReferenceBadge(reference: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    // Ordre demandé : espacement, fond, découpe, contour, puis interaction si nécessaire.
    Box(
        modifier = modifier
            .padding(2.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer, shape)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = reference,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VerseReferenceBadgePreview() {
    VerseReferenceBadge(reference = stringResource(R.string.verse_jer_7_7_reference))
}
