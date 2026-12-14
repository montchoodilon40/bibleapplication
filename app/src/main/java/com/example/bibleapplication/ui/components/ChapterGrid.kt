package com.example.bibleapplication.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.ui.atoms.ChapterNumberCell
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun ChapterGrid(
    chapterCount: Int,
    onChapterClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 64.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
    ) {
        items((1..chapterCount).toList(), key = { chapter -> chapter }) { chapter ->
            ChapterNumberCell(chapter = chapter, onClick = onChapterClick)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ChapterGridPreview() {
    BibleapplicationTheme {
        ChapterGrid(chapterCount = 150, onChapterClick = {})
    }
}
