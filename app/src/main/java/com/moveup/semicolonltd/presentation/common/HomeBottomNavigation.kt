package com.moveup.semicolonltd.presentation.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Unified Bottom Navigation Bar Component
 * 
 * A consistent bottom navigation bar used across all main screens of the app.
 * Follows Material Design 3 guidelines and implements proper state management.
 * 
 * @param currentRoute The current active route to highlight the selected tab
 * @param onHomeClick Callback when Home tab is clicked
 * @param onSearchClick Callback when Search tab is clicked
 * @param onSportsClick Callback when Sports tab is clicked
 * @param onWalletClick Callback when Wallet tab is clicked
 * @param onProfileClick Callback when Profile tab is clicked
 * @param isSearchEnabled Whether the Search tab is enabled (default: true)
 * @param isSportsEnabled Whether the Sports tab is enabled (default: true)
 * @param isWalletEnabled Whether the Wallet tab is enabled (default: true)
 * @param isProfileEnabled Whether the Profile tab is enabled (default: true)
 */
@Composable
fun UnifiedBottomNavigationBar(
    currentRoute: String,
    onHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onMatchesClick: () -> Unit,
    onWalletClick: () -> Unit,
    onProfileClick: () -> Unit,
    isSearchEnabled: Boolean = true,
    isMatchesEnabled: Boolean = true,
    isWalletEnabled: Boolean = true,
    isProfileEnabled: Boolean = true
) {
    NavigationBar(
        containerColor = NavigationTheme.ContainerWhite,
        contentColor = NavigationTheme.PrimaryBlue
    ) {
        // Home
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
            selected = currentRoute == BottomNavRoute.Home.route,
            onClick = onHomeClick,
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NavigationTheme.PrimaryBlue,
                selectedTextColor = NavigationTheme.PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = NavigationTheme.TextGray,
                unselectedTextColor = NavigationTheme.TextGray
            )
        )
        
        // Search
        NavigationBarItem(
            icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            label = { Text("Search", style = MaterialTheme.typography.labelSmall) },
            selected = currentRoute == BottomNavRoute.Search.route,
            onClick = onSearchClick,
            enabled = isSearchEnabled,
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NavigationTheme.PrimaryBlue,
                selectedTextColor = NavigationTheme.PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = NavigationTheme.TextGray,
                unselectedTextColor = NavigationTheme.TextGray
            )
        )
        
        // Matches
        NavigationBarItem(
            icon = { Icon(Icons.Default.SportsSoccer, contentDescription = "Matches") },
            label = { Text("Matches", style = MaterialTheme.typography.labelSmall) },
            selected = currentRoute == BottomNavRoute.Matches.route,
            onClick = onMatchesClick,
            enabled = isMatchesEnabled,
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NavigationTheme.PrimaryBlue,
                selectedTextColor = NavigationTheme.PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = NavigationTheme.TextGray,
                unselectedTextColor = NavigationTheme.TextGray
            )
        )
        
        // Wallet
        NavigationBarItem(
            icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Wallet") },
            label = { Text("Wallet", style = MaterialTheme.typography.labelSmall) },
            selected = currentRoute == BottomNavRoute.Wallet.route,
            onClick = onWalletClick,
            enabled = isWalletEnabled,
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NavigationTheme.PrimaryBlue,
                selectedTextColor = NavigationTheme.PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = NavigationTheme.TextGray,
                unselectedTextColor = NavigationTheme.TextGray
            )
        )
        
        // Profile
        NavigationBarItem(
            icon = { Icon(Icons.Default.PersonOutline, contentDescription = "Profile") },
            label = { Text("Profile", style = MaterialTheme.typography.labelSmall) },
            selected = currentRoute == BottomNavRoute.Profile.route,
            onClick = onProfileClick,
            enabled = isProfileEnabled,
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = NavigationTheme.PrimaryBlue,
                selectedTextColor = NavigationTheme.PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = NavigationTheme.TextGray,
                unselectedTextColor = NavigationTheme.TextGray
            )
        )
    }
}

/**
 * Legacy alias for backward compatibility
 * @deprecated Use UnifiedBottomNavigationBar instead
 */
@Deprecated(
    message = "Use UnifiedBottomNavigationBar instead",
    replaceWith = ReplaceWith("UnifiedBottomNavigationBar")
)
@Composable
fun HomeBottomNavigation(
    currentRoute: String,
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onMatchesClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    isSearchEnabled: Boolean = true,
    isMatchesEnabled: Boolean = true,
    isWalletEnabled: Boolean = true,
    isProfileEnabled: Boolean = true
) {
    UnifiedBottomNavigationBar(
        currentRoute = currentRoute,
        onHomeClick = onHomeClick,
        onSearchClick = onSearchClick,
        onMatchesClick = onMatchesClick,
        onWalletClick = onWalletClick,
        onProfileClick = onProfileClick,
        isSearchEnabled = isSearchEnabled,
        isMatchesEnabled = isMatchesEnabled,
        isWalletEnabled = isWalletEnabled,
        isProfileEnabled = isProfileEnabled
    )
}
