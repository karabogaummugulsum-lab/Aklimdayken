package com.ummugulsum.aklimdayken.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ummugulsum.aklimdayken.data.AppThemeMode
import com.ummugulsum.aklimdayken.ui.days.ImportantDaysScreen
import com.ummugulsum.aklimdayken.ui.home.HomeScreen
import com.ummugulsum.aklimdayken.ui.reminders.RemindersScreen
import com.ummugulsum.aklimdayken.ui.shopping.ShoppingScreen
import com.ummugulsum.aklimdayken.ui.tasks.TasksScreen

/** Alt menüdeki 5 sekme: adres (route), yazı ve ikon. */
enum class Destination(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Bugün", Icons.Filled.Home),
    TASKS("tasks", "Görevler", Icons.Filled.CheckCircle),
    SHOPPING("shopping", "Alışveriş", Icons.Filled.ShoppingCart),
    DAYS("days", "Günler", Icons.Filled.DateRange),
    REMINDERS("reminders", "Hatırlat", Icons.Filled.Notifications)
}

/** Sekmeler arası geçiş: geri tuşu yığını şişmesin, sekmenin durumu korunsun. */
private fun NavHostController.openTab(destination: Destination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Uygulamanın iskeleti: altta menü çubuğu, ortada seçili sekmenin ekranı.
 * NavHost = "hangi adreste hangi ekran gösterilecek" tablosu.
 */
@Composable
fun AppNavigation(
    userName: String,
    currentTheme: AppThemeMode,
    onThemeChange: (AppThemeMode) -> Unit,
    onNameChange: (String) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Android 13+: uygulama açılınca bir kez bildirim izni iste
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = { navController.openTab(dest) },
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
                HomeScreen(
                    userName = userName,
                    currentTheme = currentTheme,
                    onThemeChange = onThemeChange,
                    onNameChange = onNameChange,
                    onNavigate = { navController.openTab(it) }
                )
            }
            composable(Destination.TASKS.route) { TasksScreen() }
            composable(Destination.SHOPPING.route) { ShoppingScreen() }
            composable(Destination.DAYS.route) { ImportantDaysScreen() }
            composable(Destination.REMINDERS.route) { RemindersScreen() }
        }
    }
}
