package com.reezquiut.androidfirebase.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.reezquiut.androidfirebase.ui.screens.HomeScreen
import com.reezquiut.androidfirebase.ui.screens.LoginScreen
import com.reezquiut.androidfirebase.utils.AnalyticsManager

@Composable
fun Navigation(
    analytics: AnalyticsManager,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Routes.Login.route) {
        composable(Routes.Login.route) {
            TrackScreen(Routes.Login.route, analytics)
            LoginScreen(
                analytics = analytics,
                onLoginClick = {
                    navController.navigate(Routes.Home.route) {
                        popUpTo(Routes.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.Home.route) {
            TrackScreen(Routes.Home.route, analytics)
            HomeScreen(
                analytics = analytics,
                onLogoutClick = {
                    navController.navigate(Routes.Login.route) {
                        popUpTo(Routes.Home.route) { inclusive = true }
                    }
                }
            )
        }
    }
}

/** Registra en Analytics cada vez que se entra a una pantalla. */
@Composable
private fun TrackScreen(screenName: String, analytics: AnalyticsManager) {
    LaunchedEffect(screenName) {
        analytics.logScreenView(screenName)
    }
}
