package com.moveup.semicolonltd.presentation.settings

import androidx.compose.foundation.BorderStroke
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import coil3.compose.rememberAsyncImagePainter


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit = {},
    onNavigateToProfile: (String, String?) -> Unit = { _, _ -> },
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSportsClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onPlaygroundsClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToContactUs: () -> Unit = {},
    onNavigateToProfileEdit: (String, String?) -> Unit = { _, _ -> },
    onNavigateToLanguages: () -> Unit = {},
    onNavigateToPrivacyPolicy: () -> Unit = {},
    onNavigateToTerms: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
    onNavigateToOtp: (String) -> Unit = {},
    viewModel: SettingsViewModel = koinViewModel()
) {
    LaunchedEffect(Unit){
        viewModel.loadUserProfile()
    }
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
    val userRole by viewModel.userRole.collectAsState()
    
    val isManager = userRole == "MANAGER" || userRole == "PLAYGROUNDMASTER"
    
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
                title = { Text(stringResource(Res.string.settings_title), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.settings_back_desc))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF8F9FA)
                )
            )
        },
        bottomBar = {
            if (isManager) {
                com.moveup.semicolonltd.presentation.common.PremiumBottomNavigation(
                    currentRoute = "settings_screen",
                    onHomeClick = onHomeClick,
                    onMatchesClick = onSportsClick,
                    onPlaygroundsClick = onPlaygroundsClick,
                    onWalletClick = onWalletClick,
                    onProfileClick = {}
                )
            } else {
                com.moveup.semicolonltd.presentation.common.HomeBottomNavigation(
                    currentRoute = "profile",
                    onHomeClick = onHomeClick,
                    onSearchClick = onSearchClick,
                    onMatchesClick = onSportsClick,
                    onWalletClick = onWalletClick,
                    onProfileClick = {} // Already on settings
                )
            }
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
                            painter = painterResource( Res.drawable.profileofplayer), // Fallback
                            contentDescription = "Profile",
                            modifier = Modifier.clip(CircleShape).fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(userName ?: stringResource(Res.string.settings_user_default), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        userBio ?: stringResource(Res.string.settings_bio_default),
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.LightGray)
            }

            // --- ACCOUNT SECTION ---
            SectionHeader(stringResource(Res.string.settings_account_section))
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    SettingsRow(Icons.Outlined.Lock, stringResource(Res.string.settings_password_security), onClick = { viewModel.resetPassword() })
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    
                    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
                    SettingsRow(
                        icon = Icons.Outlined.Notifications, 
                        title = stringResource(Res.string.settings_notifications), 
                        showChevron = false,
                        onClick = { viewModel.toggleNotifications(!notificationsEnabled) }
                    ) {
                        val isDark = isSystemInDarkTheme()
                        Switch(
                            checked = notificationsEnabled, 
                            onCheckedChange = { viewModel.toggleNotifications(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF007AFF),
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = if (isDark) Color(0xFF39393D) else Color(0xFFE9E9EA),
                                uncheckedBorderColor = Color.Transparent,
                            )
                        )
                    }
                }
            }

            // --- APP PREFERENCES ---
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(stringResource(Res.string.settings_app_prefs))
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                SettingsRow(Icons.Outlined.Translate, stringResource(Res.string.settings_language), onClick = onNavigateToLanguages)
            }

            // --- SUPPORT SECTION ---
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(stringResource(Res.string.settings_support))
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column {
                    SettingsRow(Icons.Outlined.PersonSearch, stringResource(Res.string.settings_contact_social), onClick = onNavigateToContactUs)
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsRow(Icons.Outlined.Description, stringResource(Res.string.settings_terms), onClick = { onNavigateToTerms() })
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsRow(Icons.Outlined.Shield, stringResource(Res.string.settings_privacy), onClick = onNavigateToPrivacyPolicy)
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsRow(Icons.Outlined.Info, stringResource(Res.string.settings_about), onClick = { onNavigateToAbout() })
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsRow(Icons.Outlined.Delete, stringResource(Res.string.settings_delete_account), textColor = Color.Red, iconColor = Color.Red, onClick = { showDeleteDialog = true })
                }
            }

            // --- ACTION BUTTONS ---
            if (!isManager) {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onNavigateToProfile(userName ?: "", userImage) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
                ) {
                    Icon(Icons.Default.ListAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(Res.string.settings_view_full_stats), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp))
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
                Text(stringResource(Res.string.settings_logout), fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
                imageRes = Res.drawable.facelogout, // Replace with sad character image when available
                title = stringResource(Res.string.dialog_logout_title),
                description = stringResource(Res.string.dialog_logout_desc),
                primaryButtonText = stringResource(Res.string.dialog_logout_primary),
                onPrimaryClick = { 
                    viewModel.logout {
                        onNavigateToLogin() // Navigates to RoleSelectionScreen via NavGraph
                    }
                },
                secondaryButtonText = stringResource(Res.string.dialog_logout_secondary),
                onSecondaryClick = { showLogoutDialog = false }
            )
        }
        
        // Delete Account Dialog
        if (showDeleteDialog) {
            ConfirmationDialog(
                onDismissRequest = { showDeleteDialog = false },
                imageRes = Res.drawable.facelogout, // Replace with sad character image when available
                title = stringResource(Res.string.dialog_delete_title),
                description = stringResource(Res.string.dialog_delete_desc),
                primaryButtonText = stringResource(Res.string.dialog_delete_primary),
                onPrimaryClick = {
                    viewModel.logout {
                        onNavigateToLogin() // Navigates to RoleSelectionScreen via NavGraph
                    }
                },
                secondaryButtonText = stringResource(Res.string.dialog_delete_secondary),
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
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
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


