package cl.gallardo.luminapro.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomBar(nav: NavHostController, items: List<BottomItem>) {
    val backEntry by nav.currentBackStackEntryAsState()
    val current = backEntry?.destination?.route
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = current == item.route,
                onClick = { nav.navigate(item.route) },
                icon = { Icon(item.icon, null) },
                label = { Text(item.label) }
            )
        }
    }
}

data class BottomItem(val route: String, val label: String, val icon: ImageVector)