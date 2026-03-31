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
import com.moveup.semicolonltd.presentation.common.UnifiedBottomNavigationBar
import com.moveup.semicolonltd.presentation.common.BottomNavRoute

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
    onNavigateAddPlayground: () -> Unit = {},
    viewModel: MyPlaygroundsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var playgroundToDelete by remember { mutableStateOf<com.moveup.semicolonltd.domain.model.Playground?>(null) }
    val tabs = listOf("Active", "Inactive")
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Color(0xFFF9F9F9),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("My Playgrounds", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateAddPlayground) {
                        Icon(Icons.Default.Add, contentDescription = "Add Playground", modifier = Modifier.size(28.dp)
                            .border(1.dp, Color.Black, RoundedCornerShape(50)))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF9F9F9))
            )
        },
        bottomBar = {
            UnifiedBottomNavigationBar(
                currentRoute = currentRoute,
                onHomeClick = onNavigateHome,
                onSearchClick = {},
                onPlaygroundsClick = { /* Already here */ },
                onMatchesClick = onNavigateMatches,
                onWalletClick = onNavigateWallet,
                onProfileClick = onNavigateProfile,
                isManager = true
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
                    snackbarHostState.showSnackbar(error)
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
                            Text("No playgrounds found.", color = Color.Gray)
                        }
                    }
                } else {
                    items(items) { playground ->
                        PlaygroundCard(
                            playground = playground,
                            isActive = selectedTab == 0,
                            onDeleteClick = { playgroundToDelete = playground },
                            onActivateClick = { viewModel.activatePlayground(playground.id) },
                            onDeactivateClick = { viewModel.deactivatePlayground(playground.id) }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (playgroundToDelete != null) {
        DeletePlaygroundDialog(
            onConfirm = { playgroundToDelete = null }, // TODO: implement delete
            onDismiss = { playgroundToDelete = null }
        )
    }
}

@Composable
fun PlaygroundCard(
    playground: com.moveup.semicolonltd.domain.model.Playground,
    isActive: Boolean,
    onDeleteClick: () -> Unit,
    onActivateClick: () -> Unit,
    onDeactivateClick: () -> Unit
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
                coil.compose.AsyncImage(
                    model = imageUrl,
                    contentDescription = "Playground Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.staduim2),
                    contentDescription = "Playground Image",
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
                        painter = painterResource(R.drawable.bluecorrect), // Placeholder warning
                        contentDescription = "Warning",
                        tint = Color(0xFFF57C00),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Some Information Is Missing",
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
                        Icon(painter = painterResource(R.drawable.wifi), contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("Deactivate", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { /* Edit */ },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
                    ) {
                        Text("Edit", fontWeight = FontWeight.SemiBold)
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
                        Text("Delete", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onActivateClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
                    ) {
                        Text("Activate", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun DeletePlaygroundDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(100.dp).background(Color(0xFFFFCCCC), CircleShape), contentAlignment = Alignment.Center) {
                     Icon(Icons.Outlined.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(48.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Delete Playground",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.Black
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Are you sure you want to delete this playground.\nThis action will be permanently.",
                    textAlign = TextAlign.Center,
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B30))
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF3B30)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF3B30))
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}
