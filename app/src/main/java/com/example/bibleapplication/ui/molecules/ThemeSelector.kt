package com.example.bibleapplication.ui.molecules

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.R
import com.example.bibleapplication.data.settings.ThemeMode
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSelector(
    selected: ThemeMode,
    onSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val choices = listOf(
        ThemeMode.SYSTEM to R.string.theme_system,
        ThemeMode.LIGHT to R.string.theme_light,
        ThemeMode.DARK to R.string.theme_dark
    )
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        choices.forEachIndexed { index, (mode, label) ->
            SegmentedButton(
                selected = selected == mode,
                onClick = { onSelected(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, choices.size)
            ) { Text(stringResource(label)) }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ThemeSelectorPreview() {
    BibleapplicationTheme {
        ThemeSelector(ThemeMode.SYSTEM, {})
    }
}
