package com.moveup.semicolonltd.presentation.common

import androidx.compose.ui.graphics.Color

/**
 * Theme constants for bottom navigation bar
 */
object NavigationTheme {
    val PrimaryBlue = Color(0xFF007AFF)
    val TextGray = Color(0xFF8E8E93)
    val ContainerWhite = Color.White
}

/**
 * Sealed class representing bottom navigation routes
 * Provides type-safe route definitions for the bottom navigation bar
 */
sealed class BottomNavRoute(val route: String, val label: String) {
    object Home : BottomNavRoute("home", "Home")
    object Search : BottomNavRoute("search", "Search")
    object Matches : BottomNavRoute("matches", "Matches")
    object Wallet : BottomNavRoute("wallet", "Wallet")
    object Profile : BottomNavRoute("profile", "Profile")
    object Playgrounds : BottomNavRoute("playgrounds", "Playgrounds")
    
    companion object {
        fun fromRoute(route: String): BottomNavRoute? {
            return when (route) {
                Home.route -> Home
                Search.route -> Search
                Matches.route -> Matches
                Wallet.route -> Wallet
                Profile.route -> Profile
                Playgrounds.route -> Playgrounds
                else -> null
            }
        }
    }
}
