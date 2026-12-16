package com.example.bibleapplication.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bibleapplication.R
import com.example.bibleapplication.ui.navigation.DrawerDestination
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

@Composable
fun BibleDrawerContent(
    active: DrawerDestination,
    onDestinationClick: (DrawerDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        DrawerDestination.Home to (R.string.drawer_home to Icons.Default.Home),
        DrawerDestination.Books to (R.string.drawer_books to Icons.Default.Book),
        DrawerDestination.Search to (R.string.drawer_search to Icons.Default.Search),
        DrawerDestination.Favorites to (R.string.drawer_favorites to Icons.Default.Star),
        DrawerDestination.History to (R.string.drawer_history to Icons.Default.History),
        DrawerDestination.Settings to (R.string.drawer_settings to Icons.Default.Settings),
        DrawerDestination.About to (R.string.drawer_about to Icons.Default.Info)
    )
    Column(modifier = modifier.fillMaxWidth().padding(16.dp)) {
        Text(
            text = stringResource(R.string.app_title),
            modifier = Modifier.padding(16.dp)
        )
        Text(
            text = stringResource(R.string.translation_lsg_1910),
            modifier = Modifier.padding(start = 16.dp, bottom = 16.dp)
        )
        items.forEach { (destination, labelAndIcon) ->
            val (label, icon) = labelAndIcon
            NavigationDrawerItem(
                label = { Text(stringResource(label)) },
                icon = {
                    Icon(
                        icon,
                        contentDescription = stringResource(label)
                    )
                },
                selected = destination == active,
                onClick = { onDestinationClick(destination) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BibleDrawerContentPreview() {
    BibleapplicationTheme {
        BibleDrawerContent(DrawerDestination.Books, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun BibleDrawerContentDarkPreview() {
    BibleapplicationTheme(darkTheme = true, dynamicColor = false) {
        BibleDrawerContent(DrawerDestination.Books, {})
    }
}
