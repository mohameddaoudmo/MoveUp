package com.example.moveup.presentation.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash_screen")
    data object Onboarding : Screen("onboarding_screen")
    data object RoleSelection : Screen("role_selection_screen")
    data object Home : Screen("home_screen")
    data object Users : Screen("users_screen")
    data object UserDetail : Screen("user_detail_screen/{userId}") {
        fun createRoute(userId: Int) = "user_detail_screen/$userId"
    }
}
