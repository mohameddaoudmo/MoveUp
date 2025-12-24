package com.example.moveup.presentation.common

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

@Composable
fun HomeBottomNavigation(
    currentRoute: String,
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSportsClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val PrimaryBlue = Color(0xFF007AFF)
    val TextGray = Color(0xFF8E8E93)

    NavigationBar(
        containerColor = Color.White,
        contentColor = PrimaryBlue
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
            selected = currentRoute == "home",
            onClick = onHomeClick,
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryBlue,
                selectedTextColor = PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text("Search", style = MaterialTheme.typography.labelSmall) },
            selected = currentRoute == "search",
            onClick = { /* Disabled */ },
            enabled = false, // Disabled
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryBlue,
                selectedTextColor = PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray,
                disabledIconColor = TextGray.copy(alpha = 0.5f),
                disabledTextColor = TextGray.copy(alpha = 0.5f)
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.SportsSoccer, contentDescription = null) },
            label = { Text("Sports", style = MaterialTheme.typography.labelSmall) },
            selected = currentRoute == "sports",
            onClick = { /* Disabled */ },
            enabled = false, // Disabled
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryBlue,
                selectedTextColor = PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray,
                disabledIconColor = TextGray.copy(alpha = 0.5f),
                disabledTextColor = TextGray.copy(alpha = 0.5f)
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
            label = { Text("Wallet", style = MaterialTheme.typography.labelSmall) },
            selected = currentRoute == "wallet",
            onClick = onWalletClick,
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryBlue,
                selectedTextColor = PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.PersonOutline, contentDescription = null) },
            label = { Text("Profile", style = MaterialTheme.typography.labelSmall) },
            selected = currentRoute == "profile",
            onClick = { /* Disabled */ },
            enabled = false, // Disabled
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryBlue,
                selectedTextColor = PrimaryBlue,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray,
                disabledIconColor = TextGray.copy(alpha = 0.5f),
                disabledTextColor = TextGray.copy(alpha = 0.5f)
            )
        )
    }
}
