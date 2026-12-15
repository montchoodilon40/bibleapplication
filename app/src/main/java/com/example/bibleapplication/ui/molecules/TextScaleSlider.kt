package com.example.bibleapplication.ui.molecules

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.R
import com.example.bibleapplication.data.settings.AppSettings
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun TextScaleSlider(
    scale: Float,
    onScaleChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val index = AppSettings.allowedTextScales.indexOf(scale).coerceAtLeast(0)
    Column(modifier = modifier) {
        Text(stringResource(R.string.settings_preview_text))
        Slider(
            value = index.toFloat(),
            onValueChange = { onScaleChanged(AppSettings.allowedTextScales[it.toInt().coerceIn(0, 4)]) },
            valueRange = 0f..4f,
            steps = 3,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TextScaleSliderPreview() {
    BibleapplicationTheme {
        TextScaleSlider(1.0f, {})
    }
}
