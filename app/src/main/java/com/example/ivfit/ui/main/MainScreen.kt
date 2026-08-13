package com.example.ivfit.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ivfit.ui.dashboard.DashboardViewModel
import com.example.ivfit.ui.main.tabs.DashboardTab
import com.example.ivfit.ui.main.tabs.SettingsTab
import com.example.ivfit.ui.main.tabs.WeightHistoryTab
import com.example.ivfit.ui.theme.NeonGreen

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Dashboard : BottomNavItem("dashboard_tab", Icons.Default.Home, "Home")
    object Weight : BottomNavItem("weight_tab", Icons.Default.Timeline, "Stats")
    object Settings : BottomNavItem("settings_tab", Icons.Default.Person, "Profile")
}

@Composable
fun MainScreen(
    viewModel: DashboardViewModel,
    onAddProfile: () -> Unit,
    onEditProfile: (Int) -> Unit,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(BottomNavItem.Dashboard, BottomNavItem.Weight, BottomNavItem.Settings)

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.background,
                            selectedTextColor = NeonGreen,
                            indicatorColor = NeonGreen,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Dashboard.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(BottomNavItem.Dashboard.route) {
                DashboardTab(viewModel)
            }
            composable(BottomNavItem.Weight.route) {
                WeightHistoryTab(viewModel)
            }
            composable(BottomNavItem.Settings.route) {
                SettingsTab(viewModel, onAddProfile, onEditProfile, onSignOut)
            }
        }
    }
}
