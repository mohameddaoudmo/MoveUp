package com.moveup.semicolonltd.presentation.common

import androidx.compose.foundation.clickable
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import org.jetbrains.compose.resources.stringResource

// --- Colors from Premium Design ---
val PremiumPrimaryBlue = Color(0xFF007AFF)
val PremiumSurfaceWhite = Color(0xFFFFFFFF)
val PremiumTextGray = Color(0xFF888888)

@Composable
fun PremiumBottomNavigation(
    currentRoute: String,
    onHomeClick: () -> Unit,
    onMatchesClick: () -> Unit,
    onPlaygroundsClick: () -> Unit,
    onWalletClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Surface(
        color = PremiumSurfaceWhite,
        shadowElevation = 16.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PremiumBottomNavItem(
                icon = Icons.Outlined.Home,
                label = stringResource(Res.string.tab_home),
                isSelected = currentRoute == "home_screen",
                onClick = onHomeClick
            )
            PremiumBottomNavItem(
                icon = Icons.Outlined.SportsSoccer,
                label = stringResource(Res.string.tab_matches),
                isSelected = currentRoute == "matches_screen",
                onClick = onMatchesClick
            )
            PremiumBottomNavItemRes(
                resId = Res.drawable.playgroundicon,
                label = stringResource(Res.string.tab_playgrounds),
                isSelected = currentRoute == "my_playgrounds_screen",
                onClick = onPlaygroundsClick
            )
            PremiumBottomNavItem(
                icon = Icons.Outlined.AccountBalanceWallet,
                label = stringResource(Res.string.tab_wallet),
                isSelected = currentRoute == "wallet_screen",
                onClick = onWalletClick
            )
            PremiumBottomNavItem(
                icon = Icons.Outlined.PersonOutline,
                label = stringResource(Res.string.tab_profile),
                isSelected = currentRoute == "settings_screen",
                onClick = onProfileClick
            )
        }
    }
}
@Composable
private fun PremiumBottomNavItemRes(
    label: String,
    isSelected: Boolean,
    resId: org.jetbrains.compose.resources.DrawableResource = Res.drawable.playgroundicon,

    onClick: () -> Unit
) {
    val color = if (isSelected) PremiumPrimaryBlue else PremiumTextGray
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Icon(
            painter = painterResource(resId) ,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
@Composable
private fun PremiumBottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,

    onClick: () -> Unit
) {
    val color = if (isSelected) PremiumPrimaryBlue else PremiumTextGray
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

