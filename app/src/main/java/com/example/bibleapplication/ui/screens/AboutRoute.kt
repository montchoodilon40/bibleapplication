package com.example.bibleapplication.ui.screens

import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

@Composable
fun AboutRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val versionName = try {
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName
            ?: ""
    } catch (_: PackageManager.NameNotFoundException) {
        ""
    }
    AboutScreen(versionName, onBackClick, modifier)
}
