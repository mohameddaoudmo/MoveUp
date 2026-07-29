package com.moveup.semicolonltd.presentation.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.koin.compose.viewmodel.koinViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink

import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.moveup.semicolonltd.presentation.auth.LoginScreen
import com.moveup.semicolonltd.presentation.auth.OtpVerificationScreen
import com.moveup.semicolonltd.presentation.auth.PendingVerificationScreen
import com.moveup.semicolonltd.presentation.auth.SignUpScreen
import com.moveup.semicolonltd.presentation.auth.SuccessScreen
import com.moveup.semicolonltd.presentation.auth.ForgetPasswordScreen
import com.moveup.semicolonltd.presentation.auth.VerifyCodeScreen
import com.moveup.semicolonltd.presentation.auth.NewPasswordScreen
import com.moveup.semicolonltd.presentation.auth.PasswordResetSuccessScreen
import com.moveup.semicolonltd.presentation.home.HomeScreen
import com.moveup.semicolonltd.presentation.common.LocalNavAnimatedVisibilityScope
import com.moveup.semicolonltd.presentation.common.LocalSharedTransitionScope
import com.moveup.semicolonltd.presentation.home.PlayerHomeScreen
import com.moveup.semicolonltd.presentation.onboarding.OnboardingScreen
import com.moveup.semicolonltd.presentation.role_selection.RoleSelectionScreen
import com.moveup.semicolonltd.presentation.splash.SplashScreen
import com.moveup.semicolonltd.presentation.sport_selection.PickSportScreen
import com.moveup.semicolonltd.presentation.users.UsersScreen
import com.moveup.semicolonltd.presentation.notifications.NotificationsScreen
import com.moveup.semicolonltd.presentation.wallet.WalletScreen
import com.moveup.semicolonltd.presentation.wallet.TopUpScreen
import com.moveup.semicolonltd.presentation.wallet.WithdrawScreen
import com.moveup.semicolonltd.presentation.playground_details.FullScreenMapScreen
import com.moveup.semicolonltd.presentation.playground_details.PlaygroundDetailsScreen

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {


    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable(route = Screen.Splash.route) {
                SplashScreen(
                    onNavigateToHome = { /* Legacy or unused */ },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    onNavigateToOnboarding = {
                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    onNavigateToPlayerHome = {
                        navController.navigate(Screen.PlayerHome.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    },
                    onNavigateToManagerHome = {
                        navController.navigate(Screen.Home.route) {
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
                    onNavigateToHome = { _ ->
                        // Just navigate to Login, role is already saved in DataStore
                        // We remove the popUpTo to allow back navigation
                        navController.navigate(Screen.Login.route)
                    }
                )
            }

            composable(route = Screen.Login.route) {
                LoginScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNavigateToSignUp = {
                        navController.navigate(Screen.SignUp.route)
                    },
                    onNavigateAsGuest = { role ->
                        // Navigate to PickSportScreen for Guest (no bottom bar)
                        // PickSportScreen will handle next navigation based on saved role/selection
                        navController.navigate(
                            Screen.PickSport.createRoute(
                                showBottomBar = false,
                                isGuest = true
                            )
                        ) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onSignIn = { role ->
                        // Navigate based on saved role
                        val destination = when (role) {
                            "PLAYER" -> Screen.PlayerHome.createRoute(false)
                            "MANAGER", "PLAYGROUNDMASTER" -> Screen.Home.createRoute(false)
                            else -> Screen.Home.createRoute(false) // Default to Playground Master Dashboard
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToVerifyOtp = { email ->
                        navController.navigate(
                            Screen.OtpVerification.createRoute(
                                email,
                                fromLogin = true
                            )
                        )
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate(Screen.ForgetPassword.route)
                    },
                    onNavigateToPendingVerification = {
                        navController.navigate(Screen.PendingVerification.route)
                    }
                )
            }

            composable(route = Screen.SignUp.route) {
                SignUpScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNavigateToNext = { email ->
                        navController.navigate(
                            Screen.OtpVerification.createRoute(
                                email,
                                fromLogin = false
                            )
                        )
                    },
                    onNavigateToMap = {
                        navController.navigate(Screen.Map.route)
                    },
                    navController = navController
                )
            }

            composable(route = Screen.OtpVerification.route) { backStackEntry ->
                val email = backStackEntry.arguments?.getString("email") ?: ""
                val fromLogin =
                    backStackEntry.arguments?.getString("fromLogin")?.toBoolean() ?: false
                val fromForgetPassword =
                    backStackEntry.arguments?.getString("fromForgetPassword")?.toBoolean() ?: false

                OtpVerificationScreen(
                    email = email,
                    fromLogin = fromLogin,
                    fromForgetPassword = fromForgetPassword,
                    onNavigateNext = { result ->
                        if (fromForgetPassword) {
                            // result is OTP
                            navController.navigate(Screen.NewPassword.createRoute(email, result))
                        } else {
                            // result is Role
                            val role = result
                            if (fromLogin) {
                                val destination = when (role) {
                                    "PLAYER" -> Screen.PlayerHome.createRoute(false)
                                    "MANAGER", "PLAYGROUNDMASTER" -> Screen.Home.createRoute(false)
                                    else -> Screen.Home.createRoute(false)
                                }
                                navController.navigate(destination) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                }
                            } else {
                                // After sign-up success, go to the Success screen
                                navController.navigate(Screen.AuthSuccess.route) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                }
                            }
                        }
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(route = Screen.AuthSuccess.route) {
                SuccessScreen(
                    onNavigateNext = { role ->
                        // After signup success, navigate based on role
                        val destination = when (role) {
                            "PLAYER", "MANAGER", "PLAYGROUNDMASTER" -> Screen.Login.route // Go back to Login after sign up for all roles
                            else -> Screen.PickSport.createRoute(false)
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(route = Screen.PendingVerification.route) {
                PendingVerificationScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(
                route = Screen.FullScreenMap.route,
                arguments = listOf(
                    navArgument("lat") { type = NavType.StringType },
                    navArgument("lng") { type = NavType.StringType },
                    navArgument("title") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val lat = backStackEntry.arguments?.getString("lat") ?: "0.0"
                val lng = backStackEntry.arguments?.getString("lng") ?: "0.0"
                val title = backStackEntry.arguments?.getString("title") ?: "Map"
                FullScreenMapScreen(
                    lat = lat,
                    lng = lng,
                    title = title,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(route = Screen.PickSport.route) { backStackEntry ->
                val showBottomBar =
                    backStackEntry.arguments?.getString("showBottomBar")?.toBoolean() ?: false
                val isGuest = backStackEntry.arguments?.getString("isGuest")?.toBoolean() ?: false

                PickSportScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNavigateNext = { sportId, role ->
                        // Navigate based on role after sport selection
                        // Propagate isGuest flag to Home Screen
                        val destination = when (role) {
                            "PLAYER" -> Screen.PlayerHome.createRoute(isGuest = isGuest)
                            "MANAGER", "PLAYGROUNDMASTER" -> Screen.Home.createRoute(isGuest = isGuest)
                            else -> Screen.Home.createRoute(isGuest = isGuest)
                        }
                        navController.navigate(destination) {
                            popUpTo(Screen.PickSport.route) { inclusive = true }
                        }
                    },
                    showBottomBar = showBottomBar,
                    onHomeClick = {
                        navController.navigate(Screen.PlayerHome.route) {
                            popUpTo(Screen.PlayerHome.route) { inclusive = true }
                        }
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Settings.route)
                    }
                )
            }

            composable(route = Screen.PlayerHome.route) { backStackEntry ->
                val isGuest = backStackEntry.arguments?.getString("isGuest")?.toBoolean() ?: false
                CompositionLocalProvider(
                    LocalNavAnimatedVisibilityScope provides this,
                    LocalSharedTransitionScope provides this@SharedTransitionLayout
                ) {
                    PlayerHomeScreen(
                        isGuest = isGuest,
                        onNavigateToMatchDetails = { gameId ->
                            navController.navigate(Screen.MatchDetails.createRoute(gameId, isGuest))
                        },
                        onNavigateToAddMatch = {
                            navController.navigate(Screen.AddMatch.createRoute())
                        },
                        onNavigateToProfile = { _, _ -> // Name/Image ignored
                            navController.navigate(Screen.Settings.route)
                        },
                        onNavigateToPickSport = {
                            navController.navigate(Screen.PickSport.createRoute(showBottomBar = true))
                        },
                        onNavigateToLogin = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.PlayerHome.route) { inclusive = true }
                            }
                        },
                        onNavigateToSignUp = {
                            navController.navigate(Screen.SignUp.route) {
                                popUpTo(Screen.PlayerHome.route) { inclusive = true }
                            }
                        },

                        onNavigateToMatches = {
                            navController.navigate(Screen.Matches.route)
                        },
                        onNavigateToAllMatches = {
                            navController.navigate(Screen.Search.createRoute("matches"))
                        },
                        onNavigateToAllPlaygrounds = {
                            navController.navigate(Screen.Search.createRoute("playgrounds"))
                        },
                        onNavigateToSearch = {
                            navController.navigate(Screen.Search.createRoute("matches"))
                        },
                        onNavigateToPlaygroundDetails = { playgroundId ->
                            navController.navigate(Screen.PlaygroundDetails.createRoute(playgroundId))
                        },
                        onNavigateToWallet = {
                            navController.navigate(Screen.Wallet.route)
                        },
                        onNavigateToNotifications = {
                            navController.navigate(Screen.Notifications.route)
                        }
                    )
                }
            }



            composable(route = Screen.Notifications.route) {
                NotificationsScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNotificationClick = { notification ->
                        when(notification.type) {
                            "new_playground_nearby" -> {
                                notification.playgroundId?.let { id ->
                                    navController.navigate(Screen.PlaygroundDetails.createRoute(id.toString()))
                                }
                            }
                            "new_match_nearby",
                            "matches_missing_players",
                            "player_joined_match",
                            "match_notification",
                            "new_comment" -> {
                                notification.matchId?.let { id ->
                                    navController.navigate(Screen.MatchDetails.createRoute(id.toString(), isGuest = false))
                                }
                            }
                            "post_match_review" -> {
                                notification.matchId?.let { id ->
                                    navController.navigate(Screen.Reviews.createRoute("match", id.toString()))
                                }
                            }
                            "payout_failed" -> {
                                navController.navigate(Screen.Wallet.route)
                            }
                            else -> {}
                        }
                    }
                )
            }

            composable(route = Screen.Wallet.route) {
                val walletViewModel: com.moveup.semicolonltd.presentation.wallet.WalletViewModel = koinViewModel()
                val userRole by walletViewModel.userRole.collectAsState()
                val isManager = userRole == "MANAGER" || userRole == "PLAYGROUNDMASTER"

                WalletScreen(
                    viewModel = walletViewModel,
                    onHomeClick = {
                        val route = if (isManager) Screen.Home.route else Screen.PlayerHome.route
                        navController.navigate(route) {
                            popUpTo(route) { inclusive = true }
                        }
                    },
                    onSearchClick = {
                        navController.navigate(Screen.Search.route)
                    },
                    onMatchesClick = {
                        val route = if (isManager) Screen.PlaygroundMasterMatches.route else Screen.Matches.route
                        navController.navigate(route)
                    },
                    onPlaygroundsClick = {
                         if (isManager) {
                             navController.navigate(Screen.MyPlaygrounds.route)
                         } else {
                             navController.navigate(Screen.Matches.route) // Fallback for player
                         }
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onTopUpClick = {
                        navController.navigate(Screen.TopUp.route)
                    },
                    onWithdrawClick = {
                        navController.navigate(Screen.Withdraw.route)
                    },
                    onLoginClick = {
                        navController.navigate(Screen.Login.route)
                    }
                )
            }

            composable(route = Screen.TopUp.route) {
                TopUpScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onHomeClick = {
                        navController.navigate(Screen.PlayerHome.route) {
                            popUpTo(Screen.PlayerHome.route) { inclusive = true }
                        }
                    },
                    onSearchClick = {
                        navController.navigate(Screen.Search.route)
                    },
                    onMatchesClick = {
                        navController.navigate(Screen.Matches.route)
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Settings.route)
                    }
                )
            }

            composable(route = Screen.Withdraw.route) {
                WithdrawScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onHomeClick = {
                        navController.navigate(Screen.PlayerHome.route) {
                            popUpTo(Screen.PlayerHome.route) { inclusive = true }
                        }
                    },
                    onSearchClick = {
                        navController.navigate(Screen.Search.route)
                    },
                    onMatchesClick = {
                        navController.navigate(Screen.Matches.route)
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Settings.route)
                    }
                )
            }

            composable(route = Screen.MyPlaygrounds.route) {
                com.moveup.semicolonltd.presentation.playground_dashboard.MyPlaygroundsScreen(
                    currentRoute = Screen.MyPlaygrounds.route,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateHome = {
                        navController.navigate(Screen.Home.createRoute(false)) {
                            popUpTo(Screen.MyPlaygrounds.route) { inclusive = true }
                        }
                    },
                    onNavigateSearch = {},
                    onNavigateMatches = {
                        navController.navigate(Screen.PlaygroundMasterMatches.route)
                    },
                    onNavigateWallet = {
                        navController.navigate(Screen.Wallet.route)
                    },
                    onNavigateProfile = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onNavigateAddPlayground = { playgroundId ->
                        navController.navigate(Screen.AddPlaygroundMaster.createRoute(playgroundId))
                    },
                    onNavigateToContactUs = {
                        navController.navigate(Screen.ContactUs.route)
                    }
                )
            }

            // Dedicated Add Playground screen for Playground Masters
            composable(
                route = Screen.AddPlaygroundMaster.route,
                arguments = listOf(
                    navArgument("playgroundId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val playgroundId = backStackEntry.arguments?.getString("playgroundId")
                com.moveup.semicolonltd.presentation.playground_dashboard.AddPlaygroundMasterScreen(
                    onNavigateBack = { navController.popBackStack() },
                    navController = navController,
                    onNavigateToMap = {
                        navController.navigate(Screen.Map.route)
                    },
                    playgroundId = playgroundId
                )
            }

            composable(route = Screen.Home.route) {
                com.moveup.semicolonltd.presentation.playground_dashboard.PlaygroundDashboardScreen(
                    onNavigateMatches = {
                        navController.navigate(Screen.PlaygroundMasterMatches.route)
                    },
                    onNavigatePlaygrounds = {
                        navController.navigate(Screen.MyPlaygrounds.route)
                    },
                    onNavigateWallet = {
                        navController.navigate(Screen.Wallet.route)
                    },
                    onNavigateProfile = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onNavigateNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    },
                    onNavigateToPlaygroundDashboard = { playgroundId ->
                        navController.navigate(Screen.PlaygroundMasterDashboard.createRoute(playgroundId))
                    },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(route = Screen.PlaygroundMasterDashboard.route) { backStackEntry ->
                val playgroundId = backStackEntry.arguments?.getString("playgroundId") ?: ""
                com.moveup.semicolonltd.presentation.playground_dashboard.PlaygroundMasterMatchDashboardScreen(
                    playgroundId = playgroundId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateHome = {
                        navController.navigate(Screen.Home.createRoute(false)) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    },
                    onNavigateMatches = {
                        navController.navigate(Screen.PlaygroundMasterMatches.route)
                    },
                    onNavigateWallet = {
                        navController.navigate(Screen.Wallet.route)
                    },
                    onNavigateProfile = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onNavigateNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    },
                    onNavigateMatchDetails = { gameId ->
                        navController.navigate(Screen.MatchDetails.createRoute(gameId, isGuest = false))
                    }
                )
            }

            composable(route = Screen.Users.route) {
                UsersScreen()
            }

            composable(
                route = Screen.MatchDetails.route,
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = "moveup://match/{gameId}"
                        action = "android.intent.action.VIEW"
                    }
                )
            ) { backStackEntry ->
                val gameId = backStackEntry.arguments?.getString("gameId") ?: ""
                val isGuest = backStackEntry.arguments?.getString("isGuest")?.toBoolean() ?: false
                CompositionLocalProvider(
                    LocalNavAnimatedVisibilityScope provides this,
                    LocalSharedTransitionScope provides this@SharedTransitionLayout
                ) {
                    com.moveup.semicolonltd.presentation.match_details.MatchDetailsScreen(
                        gameId = gameId,
                        isGuest = isGuest,
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onJoinMatchClick = {
                            navController.navigate(Screen.LineUp.createRoute(gameId, isGuest))
                        },
                        onNavigateToLogin = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.MatchDetails.route) { inclusive = true }
                            }
                        },
                        onNavigateToSignUp = {
                            navController.navigate(Screen.SignUp.route) {
                                popUpTo(Screen.MatchDetails.route) { inclusive = true }
                            }
                        },
                        onNavigateToPlayground = { playgroundId ->
                            navController.navigate(Screen.PlaygroundDetails.createRoute(playgroundId))
                        },
                        onNavigateToReviews = { type, id ->
                            navController.navigate(Screen.Reviews.createRoute(type, id))
                        },
                        onNavigateToLineup = { matchId ->
                            navController.navigate(Screen.LineUp.createRoute(matchId, isGuest))
                        },
                        onNavigateToPlayerProfile = { userId, name, image ->
                            navController.navigate(
                                Screen.PlayerProfile.createRoute(
                                    name,
                                    image,
                                    userId
                                )
                            )
                        }
                    )
                }
            }

            composable(
                route = Screen.AddMatch.route,
                arguments = listOf(
                    navArgument("duplicateId") { 
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    navArgument("isEdit") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { backStackEntry ->
                val duplicateId = backStackEntry.arguments?.getString("duplicateId")
                val isEdit = backStackEntry.arguments?.getBoolean("isEdit") ?: false
                com.moveup.semicolonltd.presentation.add_match.AddNewMatchScreen(
                    duplicateId = duplicateId,
                    isEdit = isEdit,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onMatchCreated = {
                        navController.popBackStack()
                    },
                    onAddPlaygroundClick = {
                        navController.navigate(Screen.AddPlayground.createRoute())
                    },
                    onViewMatch = { matchId ->
                        navController.navigate(Screen.MatchDetails.createRoute(matchId)) {
                            popUpTo(Screen.AddMatch.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.AddPlayground.route,
                arguments = listOf(
                    navArgument("playgroundId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { it ->
                val playgroundId = it.arguments?.getString("playgroundId")
                com.moveup.semicolonltd.presentation.add_playground.AddPlaygroundScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateHome = {
                        navController.navigate(Screen.PlayerHome.route) {
                            popUpTo(Screen.PlayerHome.route) { inclusive = true }
                        }
                    },
                    navController = navController,
                    onNavigateToMap = {
                        navController.navigate(Screen.Map.route)
                    },
                    playgroundId = playgroundId
                )
            }

            composable(route = Screen.AllMatches.route) {
                com.moveup.semicolonltd.presentation.matches.AllMatchesScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToMatchDetails = { gameId ->
                        navController.navigate(
                            Screen.MatchDetails.createRoute(
                                gameId,
                                isGuest = false
                            )
                        )
                    }
                )
            }

            composable(route = Screen.Matches.route) {
                com.moveup.semicolonltd.presentation.matches.MatchesScreen(
                    onNavigateToMatchDetails = { gameId ->
                        navController.navigate(
                            Screen.MatchDetails.createRoute(
                                gameId,
                                isGuest = false
                            )
                        )
                    },
                    onHomeClick = {
                        navController.navigate(Screen.PlayerHome.route) {
                            popUpTo(Screen.PlayerHome.route) { inclusive = true }
                        }
                    },
                    onSearchClick = {
                        navController.navigate(Screen.Search.route)
                    },
                    onWalletClick = {
                        navController.navigate(Screen.Wallet.route)
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Settings.route)
                    }
                )
            }

            composable(route = Screen.PlaygroundMasterMatches.route) {
                com.moveup.semicolonltd.presentation.playground_dashboard.PlaygroundMasterMatchesScreen(
                    onBackClick = { navController.popBackStack() },
                    onHomeClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) { inclusive = true }
                        }
                    },
                    onMatchesClick = { /* Already here */ },
                    onPlaygroundsClick = {
                        navController.navigate(Screen.MyPlaygrounds.route)
                    },
                    onWalletClick = {
                        navController.navigate(Screen.Wallet.route)
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onNavigateNotifications = {
                        navController.navigate(Screen.Notifications.route)
                    },
                    onAddMatchClick = {
                        navController.navigate(Screen.AddMatch.createRoute())
                    },
                    onMatchClick = { matchId ->
                        navController.navigate(Screen.MatchDetails.createRoute(matchId, isGuest = false))
                    },
                    onDuplicateClick = { matchId ->
                        navController.navigate(Screen.AddMatch.createRoute(matchId))
                    }
                )
            }

            composable(route = Screen.AllPlaygrounds.route) {
                com.moveup.semicolonltd.presentation.playgrounds.AllPlaygroundsScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToPlaygroundDetails = {
                        // Should be handled if needed, currently unused in refactored flow
                    }
                )
            }

            composable(route = Screen.PlayerProfile.route) { backStackEntry ->
                val name = backStackEntry.arguments?.getString("name") ?: "Player"
                val image = backStackEntry.arguments?.getString("image")
                val userId = backStackEntry.arguments?.getString("userId")?.toIntOrNull()

                CompositionLocalProvider(
                    LocalNavAnimatedVisibilityScope provides this,
                    LocalSharedTransitionScope provides this@SharedTransitionLayout
                ) {
                    com.moveup.semicolonltd.presentation.profile.PlayerProfileScreen(
                        name = name,
                        profileImage = image,
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onNavigateToMatchDetails = { matchId ->
                            navController.navigate(
                                Screen.MatchDetails.createRoute(
                                    matchId,
                                    isGuest = false
                                )
                            )
                        },
                        onNavigateToProfile = { uid, n, i ->
                            navController.navigate(
                                Screen.PlayerProfile.createRoute(
                                    name = n,
                                    image = i,
                                    userId = uid
                                )
                            )
                        },
                        userId = userId
                    )
                }
            }

            composable(route = Screen.LineUp.route) { backStackEntry ->
                val matchId = backStackEntry.arguments?.getString("matchId") ?: ""
                val isGuest = backStackEntry.arguments?.getString("isGuest")?.toBoolean() ?: false
                com.moveup.semicolonltd.presentation.lineup.LineUpScreen(
                    matchId = matchId,
                    isGuest = isGuest,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNavigateToLogin = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.LineUp.route) { inclusive = true }
                        }
                    },
                    onNavigateToSignUp = {
                        navController.navigate(Screen.SignUp.route) {
                            popUpTo(Screen.LineUp.route) { inclusive = true }
                        }
                    },
                    onNavigateToPlayerProfile = { userId, name, image ->
                        navController.navigate(
                            Screen.PlayerProfile.createRoute(
                                name,
                                image,
                                userId
                            )
                        )
                    },
                    onNavigateToWallet = {
                        navController.navigate(Screen.Wallet.route)
                    },
                    onNavigateToMatches = {
                        navController.navigate(Screen.Matches.route)
                    }
                )
            }



            composable(route = Screen.Search.route) { backStackEntry ->
                val initialTab = backStackEntry.arguments?.getString("initialTab") ?: "matches"
                com.moveup.semicolonltd.presentation.search.SportsAppSearchScreen(
                    initialTab = initialTab,
                    onHomeClick = {
                        navController.navigate(Screen.PlayerHome.route) {
                            popUpTo(Screen.PlayerHome.route) { inclusive = true }
                        }
                    },
                    onMatchesClick = {
                        navController.navigate(Screen.Matches.route)
                    },
                    onWalletClick = {
                        navController.navigate(Screen.Wallet.route)
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Settings.route)
                    },
                    onPlaygroundClick = { playgroundId ->
                        navController.navigate(Screen.PlaygroundDetails.createRoute(playgroundId))
                    },
                    onMatchClick = { gameId ->
                        navController.navigate(
                            Screen.MatchDetails.createRoute(
                                gameId,
                                isGuest = false
                            )
                        )
                    }
                )
            }

            composable(route = Screen.Settings.route) {
                val viewModel: com.moveup.semicolonltd.presentation.settings.SettingsViewModel = koinViewModel()
                val userRole by viewModel.userRole.collectAsState()
                val isManager = userRole == "MANAGER" || userRole == "PLAYGROUNDMASTER"

                CompositionLocalProvider(
                    LocalNavAnimatedVisibilityScope provides this,
                    LocalSharedTransitionScope provides this@SharedTransitionLayout
                ) {
                    com.moveup.semicolonltd.presentation.settings.SettingsScreen(
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onNavigateToProfile = { name, image ->
                            navController.navigate(Screen.PlayerProfile.createRoute(name, image))
                        },
                        onHomeClick = {
                            val route = if (isManager) Screen.Home.route else Screen.PlayerHome.route
                            navController.navigate(route) {
                                popUpTo(route) { inclusive = true }
                            }
                        },
                        onSearchClick = {
                            navController.navigate(Screen.Search.route)
                        },
                        onSportsClick = {
                            if (isManager) {
                                navController.navigate(Screen.PlaygroundMasterMatches.route)
                            } else {
                                navController.navigate(Screen.PickSport.createRoute(showBottomBar = true))
                            }
                        },
                        onPlaygroundsClick = {
                            if (isManager) {
                                navController.navigate(Screen.MyPlaygrounds.route)
                            }
                        },
                        onWalletClick = {
                            navController.navigate(Screen.Wallet.route)
                        },
                        onNavigateToLogin = {
                            navController.navigate(Screen.RoleSelection.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        },
                        onNavigateToContactUs = {
                            navController.navigate(Screen.ContactUs.route)
                        },
                        onNavigateToProfileEdit = { name, image ->
                            navController.navigate(
                                Screen.PlayerProfileEdit.createRoute(
                                    name,
                                    image
                                )
                            )
                        },
                        onNavigateToLanguages = {
                            navController.navigate(Screen.Languages.route)
                        },
                        onNavigateToPrivacyPolicy = {
                            navController.navigate(Screen.Info.createRoute("policy"))
                        },
                        onNavigateToTerms = {
                            navController.navigate(Screen.Info.createRoute("terms"))
                        },
                        onNavigateToAbout = {
                            navController.navigate(Screen.Info.createRoute("about"))
                        },
                        onNavigateToOtp = { email ->
                            navController.navigate(
                                Screen.OtpVerification.createRoute(
                                    email,
                                    fromForgetPassword = true
                                )
                            )
                        },
                        viewModel = viewModel
                    )
                }
            }

            composable(route = Screen.Languages.route) {
                com.moveup.semicolonltd.presentation.settings.LanguagesScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onHomeClick = {
                        navController.navigate(Screen.PlayerHome.route) {
                            popUpTo(Screen.PlayerHome.route) { inclusive = true }
                        }
                    },
                    onSearchClick = {
                        navController.navigate(Screen.Search.route)
                    },
                    onSportsClick = {
                        navController.navigate(Screen.PickSport.createRoute(showBottomBar = true))
                    },
                    onWalletClick = {
                        navController.navigate(Screen.Wallet.route)
                    },
                    onProfileClick = {
                        // Navigate back to Settings
                        navController.popBackStack()
                    }
                )
            }

            composable(route = Screen.ContactUs.route) {
                com.moveup.semicolonltd.presentation.settings.ContactUsScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
            composable(route = Screen.PlayerProfileEdit.route) { backStackEntry ->
                com.moveup.semicolonltd.presentation.profile.PlayerProfileEditScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToMap = {
                        navController.navigate(Screen.Map.route)
                    },
                    navController = navController
                )
            }



            // Forget Password Flow
            composable(route = Screen.ForgetPassword.route) {
                ForgetPasswordScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onResetPasswordClick = { email ->
                        navController.navigate(
                            Screen.OtpVerification.createRoute(
                                email,
                                fromForgetPassword = true
                            )
                        )
                    }
                )
            }

            composable(route = Screen.VerifyResetCode.route) { backStackEntry ->
                val email = backStackEntry.arguments?.getString("email") ?: ""
                VerifyCodeScreen(
                    email = email,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onVerifyClick = { otp ->
                        // Navigate to New Password screen with email and OTP
                        navController.navigate(Screen.NewPassword.createRoute(email, otp))
                    },
                    onResendClick = {
                        // Handle resend logic here
                    }
                )
            }

            composable(route = Screen.NewPassword.route) { backStackEntry ->
                val email = backStackEntry.arguments?.getString("email") ?: ""
                val otp = backStackEntry.arguments?.getString("otp") ?: ""
                NewPasswordScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onUpdatePasswordClick = {
                        // Handled internally by ViewModel
                        // But if we want to navigate to success, we can observe state in screen composable
                    },
                    onNavigateToSuccess = {
                        navController.navigate(Screen.PasswordResetSuccess.route) {
                            popUpTo(Screen.ForgetPassword.route) { inclusive = true }
                        }
                    },
                    email = email,
                    otp = otp
                )
            }

            composable(route = Screen.PasswordResetSuccess.route) {
                PasswordResetSuccessScreen(
                    onBackClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.PasswordResetSuccess.route) { inclusive = true }
                        }
                    },
                    onContinueClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.PasswordResetSuccess.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(route = Screen.Map.route) {
                com.moveup.semicolonltd.presentation.map.MapScreen(
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onLocationSelected = { location ->
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            "location_result",
                            location
                        )
                        navController.popBackStack()
                    }
                )
            }

            composable(route = Screen.PlaygroundDetails.route) { backStackEntry ->
                val playgroundId = backStackEntry.arguments?.getString("playgroundId") ?: ""
                PlaygroundDetailsScreen(
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateToMatchDetails = { gameId ->
                        navController.navigate(Screen.MatchDetails.createRoute(gameId, isGuest = false))
                    },
                    onNavigateToMap = { lat, lng, title ->
                        navController.navigate(Screen.FullScreenMap.createRoute(lat, lng, title))
                    },
                    playgroundId = playgroundId
                )
            }

            composable(
                route = Screen.Reviews.route,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType },
                    navArgument("id") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: ""
                val id = backStackEntry.arguments?.getString("id") ?: ""
                com.moveup.semicolonltd.presentation.reviews.ReviewsScreen(
                    type = type,
                    id = id,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNavigateToAllReviews = { reviewType, reviewId ->
                        navController.navigate(Screen.AllReviews.createRoute(reviewType, reviewId))
                    },
                    onNavigateToProfile = { userId, name, image ->
                        navController.navigate(
                            Screen.PlayerProfile.createRoute(
                                name = name,
                                image = image,
                                userId = userId
                            )
                        )
                    },
                    onNavigateToPlayground = { playgroundId ->
                        navController.navigate(Screen.PlaygroundDetails.createRoute(playgroundId))
                    }
                )
            }

            composable(
                route = Screen.AllReviews.route,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType },
                    navArgument("id") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: ""
                val id = backStackEntry.arguments?.getString("id") ?: ""
                com.moveup.semicolonltd.presentation.reviews.AllReviewsScreen(
                    type = type,
                    id = id,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNavigateToProfile = { userId, name, image ->
                        navController.navigate(
                            Screen.PlayerProfile.createRoute(
                                name = name,
                                image = image,
                                userId = userId
                            )
                        )
                    },
                    onNavigateToPlayground = { playgroundId ->
                        navController.navigate(Screen.PlaygroundDetails.createRoute(playgroundId))
                    }
                )
            }
            composable(
                route = Screen.Info.route,
                arguments = listOf(
                    navArgument("type") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val type = backStackEntry.arguments?.getString("type") ?: ""
                com.moveup.semicolonltd.presentation.settings.InfoScreen(
                    pageType = type,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

        }
    }
}


