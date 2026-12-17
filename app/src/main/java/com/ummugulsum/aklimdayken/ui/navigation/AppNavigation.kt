package com.ummugulsum.aklimdayken.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ummugulsum.aklimdayken.data.AppThemeMode
import com.ummugulsum.aklimdayken.ui.common.PlaceholderScreen
import com.ummugulsum.aklimdayken.ui.home.HomeScreen

/** Alt menüdeki 5 sekme: adres (route), yazı ve ikon. */
enum class Destination(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Bugün", Icons.Filled.Home),
    TASKS("tasks", "Görevler", Icons.Filled.CheckCircle),
    SHOPPING("shopping", "Alışveriş", Icons.Filled.ShoppingCart),
    DAYS("days", "Günler", Icons.Filled.DateRange),
    REMINDERS("reminders", "Hatırlat", Icons.Filled.Notifications)
}

/**
 * Uygulamanın iskeleti: altta menü çubuğu, ortada seçili sekmenin ekranı.
 * NavHost = "hangi adreste hangi ekran gösterilecek" tablosu.
 */
@Composable
fun AppNavigation(currentTheme: AppThemeMode, onThemeChange: (AppThemeMode) -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = {
                            navController.navigate(dest.route) {
                                // Sekmeler arası geçişte geri tuşu yığını şişmesin
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Destination.HOME.route) {
                HomeScreen(currentTheme = currentTheme, onThemeChange = onThemeChange)
            }
            composable(Destination.TASKS.route) {
                PlaceholderScreen("✅", "Görevler", "Günlük yapılacaklar listesi Commit 2'de geliyor.")
            }
            composable(Destination.SHOPPING.route) {
                PlaceholderScreen("🛒", "Alışveriş", "Alışveriş listesi Commit 2'de geliyor.")
            }
            composable(Destination.DAYS.route) {
                PlaceholderScreen("📅", "Önemli Günler", "Doğum günleri ve sınavlar Commit 2'de geliyor.")
            }
            composable(Destination.REMINDERS.route) {
                PlaceholderScreen("🔔", "Hatırlatıcılar", "İlaç saati gibi bildirimler Commit 3'te geliyor.")
            }
        }
    }
}
