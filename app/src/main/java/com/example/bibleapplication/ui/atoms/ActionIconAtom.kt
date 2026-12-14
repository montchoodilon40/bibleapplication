package com.example.bibleapplication.ui.atoms

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import com.example.bibleapplication.R

@Composable
fun ActionIconAtom(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}

@Preview(showBackground = true)
@Composable
private fun ActionIconAtomPreview() {
    ActionIconAtom(
        icon = Icons.Filled.BookmarkBorder,
        contentDescription = stringResource(R.string.action_favorite),
        onClick = {}
    )
}
