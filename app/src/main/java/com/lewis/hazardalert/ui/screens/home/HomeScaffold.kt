package com.lewis.hazardalert.ui.screens.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lewis.hazardalert.ui.screens.contacts.ContactsScreen
import com.lewis.hazardalert.ui.screens.history.AlertHistoryScreen
import com.lewis.hazardalert.ui.screens.reports.ReportsScreen
import com.lewis.hazardalert.ui.screens.settings.SettingsScreen
import com.lewis.hazardalert.ui.theme.HazardAlertTheme

private val AccentR  = Color(0xFFF30707)
private val BgSurface = Color(0xFF141414)

data class BottomNavItem(val label: String, val icon: ImageVector, val route: String)

private val navItems = listOf(
    BottomNavItem("Home",     Icons.Default.Home,          "tab_home"),
    BottomNavItem("Contacts", Icons.Default.Contacts,      "tab_contacts"),
    BottomNavItem("Reports",  Icons.Default.BarChart,      "tab_reports"),
    BottomNavItem("History",  Icons.Default.History,       "tab_history"),
    BottomNavItem("Settings", Icons.Default.Settings,      "tab_settings"),
)

@Composable
fun HomeScaffold(rootNav: NavController) {
    val tabNav = rememberNavController()
    val backStack by tabNav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        containerColor = Color(0xFF0A0A0A),
        bottomBar = {
            NavigationBar(containerColor = BgSurface, tonalElevation = 0.dp) {
                navItems.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick  = {
                            tabNav.navigate(item.route) {
                                popUpTo(tabNav.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon  = { Icon(item.icon, item.label) },
                        label = { Text(item.label, fontSize = androidx.compose.ui.unit.TextUnit.Unspecified) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor       = AccentR,
                            selectedTextColor       = AccentR,
                            unselectedIconColor     = Color(0x80FFFFFF),
                            unselectedTextColor     = Color(0x80FFFFFF),
                            indicatorColor          = Color(0x1AF30707)
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = tabNav,
            startDestination = "tab_home",
            modifier = Modifier.padding(padding)
        ) {
            composable("tab_home")     { HomeScreen(rootNav) }
            composable("tab_contacts") { ContactsScreen() }
            composable("tab_reports")  { ReportsScreen() }
            composable("tab_history")  { AlertHistoryScreen() }
            composable("tab_settings") { SettingsScreen(rootNav) }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScaffoldPreview() {
    HazardAlertTheme {
        HomeScaffold(rootNav = rememberNavController())
    }
}

