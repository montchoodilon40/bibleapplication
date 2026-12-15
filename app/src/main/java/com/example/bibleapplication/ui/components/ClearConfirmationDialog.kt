package com.example.bibleapplication.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun ClearConfirmationDialog(
    title: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(cancelLabel) }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun ClearConfirmationDialogPreview() {
    BibleapplicationTheme {
        ClearConfirmationDialog(
            title = "Confirmer",
            confirmLabel = "Confirmer",
            cancelLabel = "Annuler",
            onConfirm = {},
            onDismiss = {}
        )
    }
}
