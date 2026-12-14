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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BibleapplicationTheme {
                BibleNavHost(
                    onShareClick = ::shareVerse,
                    onCopyClick = ::copyVerse
                )
            }
        }
    }

    private fun shareVerse(verse: Verse) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, verseContent(verse))
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_title)))
    }

    private fun copyVerse(verse: Verse) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(
            ClipData.newPlainText(verse.reference, verseContent(verse))
        )
        Toast.makeText(this, R.string.copy_confirmation, Toast.LENGTH_SHORT).show()
    }

    private fun verseContent(verse: Verse): String =
        "${verse.bookName} ${verse.reference} : ${verse.text}"
}
