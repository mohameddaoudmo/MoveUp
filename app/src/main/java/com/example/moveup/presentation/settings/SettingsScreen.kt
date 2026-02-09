package com.example.moveup.presentation.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveup.R
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope

import coil.compose.rememberAsyncImagePainter
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.moveup.presentation.common.LocalNavAnimatedVisibilityScope
import com.example.moveup.presentation.common.LocalSharedTransitionScope

// --- Custom Colors based on the image ---
val BgGray = Color(0xFFF6F6F6)
val TextBlack = Color(0xFF1D1D1D)
val TextGray = Color(0xFF8E8E93)
val DangerRed = Color(0xFFFF3B30)
val IconBlue = Color(0xFF007AFF)


@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SettingsScreen(
    name: String = "Mohammad Alaa",
    profileImage: String? = null,
    onBackClick: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSportsClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToContactUs: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    Scaffold(
        topBar = { SettingsTopBar(onBackClick = onBackClick) },
        bottomBar = {
            com.example.moveup.presentation.common.HomeBottomNavigation(
                currentRoute = "profile",
                onHomeClick = onHomeClick,
                onSearchClick = onSearchClick,
                onSportsClick = onSportsClick,
                onWalletClick = onWalletClick,
                onProfileClick = {} // Already on settings
            )
        },
        containerColor = BgGray
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Profile Section
            ProfileSection(
                name = name,
                profileImage = profileImage,
                onNavigateToProfile = onNavigateToProfile
            )
            
            Spacer(modifier = Modifier.height(20.dp))

            // Account Section
            SectionTitle(title = "Account")
            SettingsGroup {
                SettingsItem(
                    icon = Icons.Outlined.Lock,
                    title = "Password & Security",
                    onClick = {}
                )
                HorizontalDivider(color = BgGray)
                SettingsItem(
                    icon = Icons.Outlined.Notifications,
                    title = "Notifications",
                    isSwitch = true,
                    onClick = {}
                )
            }

            // Application Preferences
            SectionTitle(title = "Application Preferences")
            SettingsGroup {
                SettingsItem(
                    icon = Icons.Default.Translate,
                    title = "Language",
                    onClick = {}
                )
            }

            // Support Section
            SectionTitle(title = "Support")
            SettingsGroup {
                SettingsItem(
                    icon = Icons.Outlined.People,
                    title = "Player Info",
                    onClick = onNavigateToProfile
                )
                HorizontalDivider(color = BgGray)
                SettingsItem(
                    icon = Icons.Outlined.SupportAgent, 
                    title = "Contact Us & Social Media",
                    onClick = onNavigateToContactUs
                )
                HorizontalDivider(color = BgGray)
                SettingsItem(icon = Icons.Outlined.HelpOutline, title = "Help Center")
                HorizontalDivider(color = BgGray)
                SettingsItem(icon = Icons.Outlined.Description, title = "Terms of Service")
                HorizontalDivider(color = BgGray)
                SettingsItem(icon = Icons.Outlined.Security, title = "Privacy Policy")
                HorizontalDivider(color = BgGray)
                SettingsItem(icon = Icons.Outlined.Info, title = "About")
                HorizontalDivider(color = BgGray)
                SettingsItem(
                    icon = Icons.Outlined.Delete,
                    title = "Delete Account",
                    titleColor = DangerRed,
                    iconColor = DangerRed,
                    showArrow = true
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Version Info
            Text(
                text = "Version 2.1.0",
                style = MaterialTheme.typography.bodyMedium,
                color = TextGray,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Logout Button
            OutlinedButton(
                onClick = { 
                    viewModel.logout {
                        onNavigateToLogin()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                border = BorderStroke(1.dp, DangerRed),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// --- Components ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                "Settings",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = BgGray
        )
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProfileSection(
    name: String,
    profileImage: String?,
    onNavigateToProfile: () -> Unit = {}
) {
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalNavAnimatedVisibilityScope.current
    
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToProfile() }
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Image with Shared Element Transition
            if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                with(sharedTransitionScope) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        modifier = Modifier                           .sharedElement(
                            rememberSharedContentState(key = "profile_image"),
                            animatedVisibilityScope = animatedVisibilityScope
                        )                        .size(50.dp)

                            .clip(CircleShape)

                    ) {
                    Image(
                        painter = rememberAsyncImagePainter(model = profileImage ?: R.drawable.profileofplayer),
                        contentDescription = "Profile",
                        contentScale = ContentScale.Crop,
                    )
                }}
            } else {
                Image(
                    painter = rememberAsyncImagePainter(model = profileImage ?: R.drawable.profileofplayer),
                    contentDescription = "Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextBlack
                )
                Text(
                    text = "Passionate midfielder with 5+ Ex..",
                    fontSize = 14.sp,
                    color = TextGray,
                    maxLines = 1
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Edit Profile",
                tint = TextGray
            )
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        color = TextGray,
        fontSize = 14.sp,
        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
    )
}

@Composable
fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White),
        content = content
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    titleColor: Color = TextBlack,
    iconColor: Color = IconBlue,
    isSwitch: Boolean = false,
    showArrow: Boolean = true,
    onClick: () -> Unit = {}
) {
    var switchState by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (isSwitch) switchState = !switchState
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            color = titleColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )

        if (isSwitch) {
            Switch(
                checked = switchState,
                onCheckedChange = { switchState = it },
                modifier = Modifier.height(20.dp)
            )
        } else if (showArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.LightGray
            )
        }
    }
}
