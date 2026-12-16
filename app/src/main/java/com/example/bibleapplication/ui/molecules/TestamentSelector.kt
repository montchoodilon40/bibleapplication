package com.example.bibleapplication.ui.molecules

import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.bibleapplication.ui.theme.BarLight
import com.example.bibleapplication.ui.theme.BarDark
import com.example.bibleapplication.ui.theme.PageLight
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.R
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun TestamentSelector(
    selectedIndex: Int,
    onSelectionChanged: (Int) -> Unit
) {
    PrimaryTabRow(
        selectedTabIndex = selectedIndex,
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (MaterialTheme.colorScheme.background == PageLight) BarLight else BarDark
    ) {
        listOf(
            R.string.old_testament,
            R.string.new_testament
        ).forEachIndexed { index, labelResId ->
            Tab(
                selected = selectedIndex == index,
                onClick = { onSelectionChanged(index) },
                text = { Text(text = stringResource(labelResId)) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TestamentSelectorPreview() {
    BibleapplicationTheme {
        TestamentSelector(selectedIndex = 0, onSelectionChanged = {})
    }
}
