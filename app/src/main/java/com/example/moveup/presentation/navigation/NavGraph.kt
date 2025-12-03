package com.example.moveup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.moveup.presentation.home.HomeScreen
import com.example.moveup.presentation.onboarding.OnboardingScreen
import com.example.moveup.presentation.role_selection.RoleSelectionScreen
import com.example.moveup.presentation.splash.SplashScreen
import com.example.moveup.presentation.users.UsersScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(route = Screen.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.RoleSelection.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.RoleSelection.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.Home.route) {
            HomeScreen(
                onNavigateToUsers = {
                    navController.navigate(Screen.Users.route)
                }
            )
        }

        composable(route = Screen.Users.route) {
            UsersScreen()
        }

        // Add more destinations here
    }
}
