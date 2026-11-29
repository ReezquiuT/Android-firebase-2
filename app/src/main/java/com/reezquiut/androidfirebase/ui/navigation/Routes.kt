package com.reezquiut.androidfirebase.ui.navigation

sealed class Routes(val route: String) {
    data object Login : Routes("login")
    data object Home : Routes("home")
    data object SignUp : Routes("sign_up")
    data object ForgotPassword : Routes("forgot_password")
}
