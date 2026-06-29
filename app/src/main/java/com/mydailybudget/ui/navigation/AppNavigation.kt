package com.mydailybudget.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mydailybudget.ui.screens.home.HomeViewModel
import com.mydailybudget.ui.screens.main.MainScreen
import com.mydailybudget.ui.screens.splash.SplashScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    homeViewModel: HomeViewModel,
    onRequestNotificationPermission: () -> Unit = {}
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onFinished = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Main.route) {
            MainScreen(
                viewModel = homeViewModel,
                onRequestNotificationPermission = onRequestNotificationPermission
            )
        }
    }
}
