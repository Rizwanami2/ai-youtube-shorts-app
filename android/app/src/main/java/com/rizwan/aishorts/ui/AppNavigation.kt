package com.rizwan.aishorts.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rizwan.aishorts.data.AppPreferences
import com.rizwan.aishorts.update.UpdateChecker

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val preferences = remember { AppPreferences(context) }
    val updateChecker = remember { UpdateChecker(context) }

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                backendUrl = preferences.getBackendUrl(),
                onCreateClick = { navController.navigate("create") },
                onSettingsClick = { navController.navigate("settings") }
            )
        }
        composable("create") {
            CreateVideoScreen(
                preferences = preferences,
                onBackClick = { navController.popBackStack() },
                onOpenSettings = { navController.navigate("settings") }
            )
        }
        composable("settings") {
            SettingsScreen(
                preferences = preferences,
                updateChecker = updateChecker,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
