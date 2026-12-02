package com.rizwan.aishorts.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.rizwan.aishorts.update.UpdateChecker

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val updateChecker = UpdateChecker(androidx.compose.ui.platform.LocalContext.current)

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(onSettingsClick = { navController.navigate("settings") })
        }
        composable("settings") {
            SettingsScreen(updateChecker = updateChecker, currentVersionCode = 1)
        }
        composable("create") {
            CreateVideoScreen()
        }
    }
}
