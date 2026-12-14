package com.example.bibleapplication.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.R
import com.example.bibleapplication.ui.components.ChapterGrid
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChaptersScreen(
    bookName: String,
    chapterCount: Int,
    onBackClick: () -> Unit,
    onChapterClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = bookName) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        ChapterGrid(
            chapterCount = chapterCount,
            onChapterClick = onChapterClick,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ChaptersScreenPreview() {
    BibleapplicationTheme {
        ChaptersScreen(
            bookName = "Psaumes",
            chapterCount = 150,
            onBackClick = {},
            onChapterClick = {}
        )
    }
}
