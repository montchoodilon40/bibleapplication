package com.example.bibleapplication.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.ui.state.ReadingUiState
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun ReadingFeedbackContent(
    state: ReadingUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (state) {
            ReadingUiState.Loading -> CircularProgressIndicator()
            is ReadingUiState.Error -> Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(state.messageResId),
                    style = MaterialTheme.typography.bodyLarge
                )
                Button(onClick = onRetry) {
                    Text(text = stringResource(R.string.retry))
                }
            }
            is ReadingUiState.Success -> Unit
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ReadingLoadingPreview() {
    BibleapplicationTheme {
        ReadingFeedbackContent(
            state = ReadingUiState.Loading,
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ReadingErrorPreview() {
    BibleapplicationTheme {
        ReadingFeedbackContent(
            state = ReadingUiState.Error(R.string.reading_error_message),
            onRetry = {}
        )
    }
}
