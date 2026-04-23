package com.moveup.semicolonltd.presentation.playground_dashboard

import coil.compose.AsyncImage
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.presentation.common.PremiumBottomNavigation
import com.moveup.semicolonltd.presentation.settings.ConfirmationDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyPlaygroundsScreen(
    currentRoute: String,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateSearch: () -> Unit,
    onNavigateMatches: () -> Unit,
    onNavigateWallet: () -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigateNotifications: () -> Unit = {},
    onNavigateAddPlayground: (String?) -> Unit = {},
    onNavigateToContactUs: () -> Unit = {},
    viewModel: MyPlaygroundsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    LaunchedEffect(Unit) {     viewModel.   loadPlaygrounds()
    }
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var playgroundToDelete by remember { mutableStateOf<com.moveup.semicolonltd.domain.model.Playground?>(null) }
    var showDeactivateErrorDialog by remember { mutableStateOf(false) }
    val tabs = listOf(stringResource(R.string.tab_active), stringResource(R.string.tab_inactive))
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Color(0xFFF9F9F9),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.title_my_playgrounds), fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateNotifications) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = stringResource(R.string.action_notifications),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(onClick = { onNavigateAddPlayground(null) }) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.action_add_playground), modifier = Modifier.size(28.dp)
                            .border(1.dp, Color.Black, RoundedCornerShape(50)))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF9F9F9))
            )
        },
        bottomBar = {
            PremiumBottomNavigation(
                currentRoute = currentRoute,
                onHomeClick = onNavigateHome,
                onMatchesClick = onNavigateMatches,
                onPlaygroundsClick = { /* Already here */ },
                onWalletClick = onNavigateWallet,
                onProfileClick = onNavigateProfile
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            // Segmented Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE2EBF5)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Color.White else Color.Transparent)
                            .clickable { selectedTab = index },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.Black else Color.Black.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val items = if (selectedTab == 0) state.activePlaygrounds else state.inactivePlaygrounds

            LaunchedEffect(state.error, state.successMessage) {
                val error = state.error
                if (error != null) {
                    if (error.contains("active matches", ignoreCase = true) || error.contains("مباريات نشطة")) {
                        showDeactivateErrorDialog = true
                    } else {
                        snackbarHostState.showSnackbar(error)
                    }
                    viewModel.clearMessages()
                }
                val successMessage = state.successMessage
                if (successMessage != null) {
                    snackbarHostState.showSnackbar(successMessage)
                    viewModel.clearMessages()
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                if (state.isLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (items.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.no_playgrounds_found), color = Color.Gray)
                        }
                    }
                } else {
                    items(items) { playground ->
                        PlaygroundCard(
                            playground = playground,
                            isActive = selectedTab == 0,
                            onDeleteClick = { playgroundToDelete = playground },
                            onActivateClick = { viewModel.activatePlayground(playground.id) },
                            onDeactivateClick = { viewModel.deactivatePlayground(playground.id) },
                            onEditClick = { onNavigateAddPlayground(playground.id.toString()) }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (playgroundToDelete != null) {
        ConfirmationDialog(
            onDismissRequest = { playgroundToDelete = null },
            imageRes = R.drawable.facelogout,
            title = stringResource(R.string.dialog_delete_playground_title),
            description = stringResource(R.string.dialog_delete_playground_desc),
            primaryButtonText = stringResource(R.string.dialog_delete_playground_primary),
            onPrimaryClick = {
                playgroundToDelete?.let { viewModel.deletePlayground(it.id) }
                playgroundToDelete = null
            },
            secondaryButtonText = stringResource(R.string.dialog_delete_playground_secondary),
            onSecondaryClick = { playgroundToDelete = null }
        )
    }

    // Deactivate Error Dialog (Active Matches)
    if (showDeactivateErrorDialog) {
        ConfirmationDialog(
            onDismissRequest = { showDeactivateErrorDialog = false },
            imageRes = R.drawable.facelogout,
            title = stringResource(R.string.title_deactivation_failed),
            description = stringResource(R.string.msg_active_matches_error),
            primaryButtonText = stringResource(R.string.tab_contact_us),
            onPrimaryClick = {
                onNavigateToContactUs()
                showDeactivateErrorDialog = false
            },
            secondaryButtonText = ""
        )
    }
}

@Composable
fun PlaygroundCard(
    playground: com.moveup.semicolonltd.domain.model.Playground,
    isActive: Boolean,
    onDeleteClick: () -> Unit,
    onActivateClick: () -> Unit,
    onDeactivateClick: () -> Unit,
    onEditClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            val imageUrl = playground.image.ifEmpty { null }
            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = stringResource(R.string.label_playground_image),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.staduim2),
                    contentDescription = stringResource(R.string.label_playground_image),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = playground.name,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(4.dp))

            val location = if (playground.city.isNotEmpty()) "${playground.address} • ${playground.city}" else playground.address
            Text(
                text = location,
                fontSize = 14.sp,
                color = Color.Gray
            )

            val hasMissingInfo = playground.telephone.isEmpty() || playground.email.isEmpty()
            if (hasMissingInfo) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFFFFF4E5), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.bluecorrect),
                        contentDescription = stringResource(R.string.label_warning),
                        tint = Color(0xFFF57C00),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.msg_missing_info),
                        color = Color(0xFFF57C00),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isActive) {
                    OutlinedButton(
                        onClick = onDeactivateClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF007AFF)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF007AFF))
                    ) {
                        Text(stringResource(R.string.action_deactivate), fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onEditClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
                    ) {
                        Text(stringResource(R.string.action_edit), fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF3B30)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF3B30))
                    ) {
                        Text(stringResource(R.string.action_delete), fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onActivateClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
                    ) {
                        Text(stringResource(R.string.action_activate), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// DeletePlaygroundDialog removed in favor of using the global ConfirmationDialog
