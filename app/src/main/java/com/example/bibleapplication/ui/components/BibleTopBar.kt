package com.example.bibleapplication.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.ui.theme.BibleapplicationTheme
import com.example.bibleapplication.ui.theme.BarLight
import com.example.bibleapplication.ui.theme.BarDark
import com.example.bibleapplication.ui.theme.OnBarLight
import com.example.bibleapplication.ui.theme.OnBarDark
import com.example.bibleapplication.ui.theme.PageLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleTopBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    val headerContainer = if (MaterialTheme.colorScheme.background == PageLight) BarLight else BarDark
    val headerContent = if (MaterialTheme.colorScheme.background == PageLight) OnBarLight else OnBarDark
    androidx.compose.foundation.layout.Column {
    TopAppBar(
        title = title,
        navigationIcon = navigationIcon ?: {},
        actions = actions,
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = headerContainer,
            titleContentColor = headerContent,
            navigationIconContentColor = headerContent,
            actionIconContentColor = headerContent
        )
    )
    HorizontalDivider(
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
    }
}

@Preview(showBackground = true)
@Composable
private fun BibleTopBarLightPreview() {
    BibleapplicationTheme(darkTheme = false, dynamicColor = false) {
        BibleTopBar(title = { Text("La Sainte Bible") })
    }
}

@Preview(showBackground = true)
@Composable
private fun BibleTopBarDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        BibleTopBar(title = { Text("La Sainte Bible") })
    }
}
