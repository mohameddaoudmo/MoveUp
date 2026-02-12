package com.example.moveup.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Logout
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.example.moveup.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit = {},
    onNavigateToProfile: (String, String?) -> Unit = { _, _ -> },
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSportsClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToContactUs: () -> Unit = {},
    onNavigateToProfileEdit: (String, String?) -> Unit = { _, _ -> },
    onNavigateToLanguages: () -> Unit = {},
    onNavigateToPrivacyPolicy: () -> Unit = {},
    onNavigateToOtp: (String) -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    // Dialog states
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val navigateToOtp by viewModel.navigateToOtp.collectAsState(initial = null)
    val isLoading by viewModel.isLoading.collectAsState(initial = false)
    val isProfileLoading by viewModel.isProfileLoading.collectAsState()
    val error by viewModel.error.collectAsState(initial = null)
    
    // Profile Data
    val userName by viewModel.userName.collectAsState(initial = "")
    val userImage by viewModel.userImage.collectAsState(initial = null)
    val userBio by viewModel.userBio.collectAsState(initial = null)
    
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(navigateToOtp) {
        navigateToOtp?.let { email ->
             onNavigateToOtp(email)
             viewModel.onOtpNavigationHandled()
        }
    }
    
    LaunchedEffect(error) {
        error?.let { msg ->
            snackbarHostState.showSnackbar(message = msg)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF8F9FA)
                )
            )
        },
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
        containerColor = Color(0xFFF8F9FA) // Light grey background
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
             if (isProfileLoading) {
                 SettingsShimmer()
             } else {
                 Column(
                     modifier = Modifier
                         .fillMaxSize()
                         .verticalScroll(rememberScrollState())
                 ) {
            // --- PROFILE HEADER ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToProfileEdit(userName ?: "", userImage) }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(60.dp)) {
                    if (userImage != null) {
                        Image(
                            painter = rememberAsyncImagePainter(model = userImage),
                            contentDescription = "Profile",
                            modifier = Modifier.clip(CircleShape).fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.profileofplayer), // Fallback
                            contentDescription = "Profile",
                            modifier = Modifier.clip(CircleShape).fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(userName ?: "User Name", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        userBio ?: "Available",
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.LightGray)
            }

            // --- ACCOUNT SECTION ---
            SectionHeader("Account")
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    SettingsRow(Icons.Outlined.Lock, "Password & Security", onClick = { viewModel.resetPassword() })
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    
                    var notificationsEnabled by remember { mutableStateOf(false) }
                    SettingsRow(
                        icon = Icons.Outlined.Notifications, 
                        title = "Notifications", 
                        showChevron = false,
                        onClick = { notificationsEnabled = !notificationsEnabled }
                    ) {
                        Switch(
                            checked = notificationsEnabled, 
                            onCheckedChange = { notificationsEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF007AFF)
                            )
                        )
                    }
                }
            }

            // --- APP PREFERENCES ---
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("Application Preferences")
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                SettingsRow(Icons.Outlined.Translate, "Language", onClick = onNavigateToLanguages)
            }

            // --- SUPPORT SECTION ---
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("Support")
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    SettingsRow(Icons.Outlined.PersonSearch, "Contact Us & Social Media", onClick = onNavigateToContactUs)
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsRow(Icons.Outlined.Description, "Terms of Service", onClick = {})
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsRow(Icons.Outlined.Shield, "Privacy Policy", onClick = onNavigateToPrivacyPolicy)
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsRow(Icons.Outlined.Info, "About", onClick = {})
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsRow(Icons.Outlined.Delete, "Delete Account", textColor = Color.Red, iconColor = Color.Red, onClick = { showDeleteDialog = true })
                }
            }

            // --- ACTION BUTTONS ---
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { onNavigateToProfile(userName ?: "", userImage) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
            ) {
                Icon(Icons.Default.ListAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Full Stats", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = { 
                    showLogoutDialog = true
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.Red),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
      }
      
      if (isLoading) {
          CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
      }
    }
        
        // Logout Dialog
        if (showLogoutDialog) {
            ConfirmationDialog(
                onDismissRequest = { showLogoutDialog = false },
                imageRes = R.drawable.facelogout, // Replace with sad character image when available
                title = "Before you go",
                description = "There are still wonderful matches waiting for you. Are you sure you want to log out?",
                primaryButtonText = "Log Out",
                onPrimaryClick = { 
                    viewModel.logout {
                        onNavigateToLogin()
                    }
                },
                secondaryButtonText = "Stay",
                onSecondaryClick = { showLogoutDialog = false }
            )
        }
        
        // Delete Account Dialog
        if (showDeleteDialog) {
            ConfirmationDialog(
                onDismissRequest = { showDeleteDialog = false },
                imageRes = R.drawable.facelogout, // Replace with sad character image when available
                title = "Delete Account",
                description = "This will permanently delete your account and you may miss future matches. Are you sure?",
                primaryButtonText = "Delete Account",
                onPrimaryClick = { 
                    // TODO: Handle delete account logic
                    showDeleteDialog = false
                },
                secondaryButtonText = "Cancel",
                onSecondaryClick = { showDeleteDialog = false }
            )
        }
    }
}

@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    iconColor: Color = Color(0xFF007AFF),
    textColor: Color = Color.Black,
    showChevron: Boolean = true,
    onClick: () -> Unit,
    content: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = textColor,
            modifier = Modifier.weight(1f)
        )
        if (content != null) {
            content()
        } else if (showChevron) {
            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.LightGray
            )
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = Color.Gray,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}
