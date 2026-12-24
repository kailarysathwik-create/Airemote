package com.airremote.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.airremote.app.settings.SettingsScreen
import com.airremote.app.settings.SettingsViewModel
import com.airremote.app.tv.TVHomeScreen
import com.airremote.app.tv.TVViewModel

object NavRoutes {
    const val TV_HOME = "tv_home"
    const val SETTINGS = "settings"
}

@Composable
fun AirRemoteNavigation(
    tvViewModel: TVViewModel,
    settingsViewModel: SettingsViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.TV_HOME
    ) {
        composable(NavRoutes.TV_HOME) {
            TVHomeScreen(
                viewModel = tvViewModel,
                onNavigateToSettings = {
                    navController.navigate(NavRoutes.SETTINGS)
                }
            )
        }

        composable(NavRoutes.SETTINGS) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
