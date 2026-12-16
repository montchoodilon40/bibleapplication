package com.example.bibleapplication.ui.molecules

import androidx.compose.foundation.layout.Column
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
import com.example.bibleapplication.data.settings.ReadingMode
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingModeSelector(
    selected: ReadingMode,
    onSelected: (ReadingMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val choices = listOf(
        Triple(ReadingMode.CARDS, R.string.reading_mode_cards, R.string.reading_mode_cards_description),
        Triple(
            ReadingMode.CONTINUOUS,
            R.string.reading_mode_continuous,
            R.string.reading_mode_continuous_description
        )
    )
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        choices.forEachIndexed { index, (mode, label, description) ->
            SegmentedButton(
                selected = selected == mode,
                onClick = { onSelected(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, choices.size),
                modifier = Modifier.weight(1f)
            ) {
                Column {
                    Text(stringResource(label))
                    Text(
                        text = stringResource(description),
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReadingModeSelectorPreview() {
    BibleapplicationTheme {
        ReadingModeSelector(ReadingMode.CARDS, {}, Modifier)
    }
}

@Preview(showBackground = true)
@Composable
private fun ReadingModeSelectorDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        ReadingModeSelector(ReadingMode.CONTINUOUS, {})
    }
}
