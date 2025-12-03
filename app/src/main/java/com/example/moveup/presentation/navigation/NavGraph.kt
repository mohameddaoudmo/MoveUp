package com.example.moveup.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.moveup.presentation.auth.LoginScreen
import com.example.moveup.presentation.auth.OtpVerificationScreen
import com.example.moveup.presentation.auth.SignUpScreen
import com.example.moveup.presentation.auth.SuccessScreen
import com.example.moveup.presentation.home.HomeScreen
import com.example.moveup.presentation.home.PlayerHomeScreen
import com.example.moveup.presentation.onboarding.OnboardingScreen
import com.example.moveup.presentation.role_selection.RoleSelectionScreen
import com.example.moveup.presentation.splash.SplashScreen
import com.example.moveup.presentation.sport_selection.PickSportScreen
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
                onNavigateToHome = { selectedRole ->
                    // Navigate based on selected role
                    val destination = when (selectedRole) {
                        "PLAYER" -> Screen.Login.route // Player goes to login then PlayerHome
                        "MANAGER" -> Screen.Login.route // Manager goes to login (can create ManagerHome later)
                        else -> Screen.Login.route
                    }
                    navController.navigate(destination) {
                        popUpTo(Screen.RoleSelection.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.Login.route) {
            LoginScreen(
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route)
                },
                onNavigateAsGuest = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onSignIn = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.SignUp.route) {
            SignUpScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateToNext = { email ->
                    navController.navigate(Screen.OtpVerification.createRoute(email))
                }
            )
        }

        composable(route = Screen.OtpVerification.route) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            OtpVerificationScreen(
                email = email,
                onNavigateNext = {
                    navController.navigate(Screen.AuthSuccess.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = Screen.AuthSuccess.route) {
            SuccessScreen(
                onNavigateNext = {
                    navController.navigate(Screen.PickSport.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.PickSport.route) {
            PickSportScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onNavigateNext = { sportId ->
                    // You might want to save the sportId here or pass it to Home
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.PickSport.route) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.PlayerHome.route) {
            PlayerHomeScreen()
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
