package com.example.bibleapplication

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.navigation.BibleNavHost
import com.example.bibleapplication.ui.theme.BibleapplicationTheme
import com.example.bibleapplication.BibleApplication
import com.example.bibleapplication.data.settings.AppSettings
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.material3.CircularProgressIndicator

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val application = applicationContext as BibleApplication
            val settingsState = produceState<AppSettings?>(null) {
                application.appContainer.settingsRepository.observeSettings()
                    .collect { settings -> value = settings }
            }.value
            if (settingsState == null) {
                Box(modifier = androidx.compose.ui.Modifier.fillMaxSize())
            } else {
                BibleapplicationTheme(themeMode = settingsState.themeMode) {
                    BibleNavHost(
                        onShareClick = ::shareVerse,
                        onCopyClick = ::copyVerse,
                        textScale = settingsState.textScale,
                        readingMode = settingsState.readingMode,
                        onShareTextClick = ::shareText,
                        onCopyTextClick = ::copyFormattedText
                    )
                }
            }
        }
    }

    private fun shareVerse(verse: Verse) {
        shareText(verseContent(verse))
    }

    private fun shareText(text: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_title)))
    }

    private fun copyVerse(verse: Verse) {
        copyText(verse.reference, verseContent(verse))
    }

    private fun copyFormattedText(text: String) {
        copyText(getString(R.string.action_copy), text)
    }

    private fun copyText(label: String, text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(
            ClipData.newPlainText(label, text)
        )
        Toast.makeText(this, R.string.copy_confirmation, Toast.LENGTH_SHORT).show()
    }

    private fun verseContent(verse: Verse): String =
        "${verse.bookName} ${verse.reference} : ${verse.text}"
}
