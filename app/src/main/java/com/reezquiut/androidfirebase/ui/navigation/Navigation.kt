package com.reezquiut.androidfirebase.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.reezquiut.androidfirebase.ui.screens.HomeScreen
import com.reezquiut.androidfirebase.ui.screens.LoginScreen
import com.reezquiut.androidfirebase.ui.screens.auth.ForgotPasswordScreen
import com.reezquiut.androidfirebase.ui.screens.auth.SignUpScreen
import com.reezquiut.androidfirebase.utils.AnalyticsManager
import com.reezquiut.androidfirebase.utils.AuthManager

@Composable
fun Navigation(
    analytics: AnalyticsManager,
    auth: AuthManager,
    navController: NavHostController = rememberNavController()
) {
    // Si ya hay una sesión abierta, la app empieza directo en Inicio
    val startDestination =
        if (auth.getCurrentUser() == null) Routes.Login.route else Routes.Home.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.Login.route) {
            TrackScreen(Routes.Login.route, analytics)
            LoginScreen(
                analytics = analytics,
                auth = auth,
                onLoginSuccess = {
                    navController.navigate(Routes.Home.route) {
                        popUpTo(Routes.Login.route) { inclusive = true }
                    }
                },
                onSignUpClick = { navController.navigate(Routes.SignUp.route) },
                onForgotPasswordClick = { navController.navigate(Routes.ForgotPassword.route) }
            )
        }
        composable(Routes.SignUp.route) {
            TrackScreen(Routes.SignUp.route, analytics)
            SignUpScreen(
                analytics = analytics,
                auth = auth,
                // Al crear la cuenta, Firebase ya deja la sesión abierta
                onSignUpSuccess = {
                    navController.navigate(Routes.Home.route) {
                        popUpTo(Routes.Login.route) { inclusive = true }
                    }
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable(Routes.ForgotPassword.route) {
            TrackScreen(Routes.ForgotPassword.route, analytics)
            ForgotPasswordScreen(
                analytics = analytics,
                auth = auth,
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable(Routes.Home.route) {
            TrackScreen(Routes.Home.route, analytics)
            HomeScreen(
                analytics = analytics,
                auth = auth,
                onLogout = {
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
