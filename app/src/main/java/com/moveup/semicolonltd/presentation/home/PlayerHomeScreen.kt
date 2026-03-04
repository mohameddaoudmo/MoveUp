package com.moveup.semicolonltd.presentation.home

import android.util.Log
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.moveup.semicolonltd.R
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

import com.moveup.semicolonltd.presentation.common.LocalNavAnimatedVisibilityScope
import com.moveup.semicolonltd.presentation.common.LocalSharedTransitionScope
import androidx.compose.ui.res.stringResource


// --- Colors ---
val PrimaryBlue = Color(0xFF007AFF)
val CardYellow = Color(0xFFFFC107)
val TextBlack = Color(0xFF1A1A1A)
val TextGray = Color(0xFF8E8E93)
val BackgroundWhite = Color(0xFFF9F9F9)

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PlayerHomeScreen(
    viewModel: PlayerHomeViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    isGuest: Boolean = false,
    onNavigateToMatchDetails: (String) -> Unit = {},
    onNavigateToAddMatch: () -> Unit = {},
    onNavigateToProfile: (String, String?) -> Unit = { _, _ -> },
    onNavigateToPickSport: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToSignUp: () -> Unit = {},
    onNavigateToAllMatches: () -> Unit = {},
    onNavigateToAllPlaygrounds: () -> Unit = {},
    onNavigateToSearch: () -> Unit = {},
    onNavigateToPlaygroundDetails: (String) -> Unit = {},
    onNavigateToWallet: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToMatches: () -> Unit = {}
) {
    var showLoginDialog by remember { mutableStateOf(false) }

    val nearbyMatchesState by viewModel.nearbyMatchesState.collectAsState()
    val nearbyPlaygroundsState by viewModel.nearbyPlaygroundsState.collectAsState()
    val userProfileImage by viewModel.userProfileImage.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val upcomingMatch by viewModel.upcomingMatch.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    // Request location permission
    val locationPermissionState = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    // Load matches and playgrounds only once when screen is first composed
    LaunchedEffect(Unit) {
        // Request permissions first if not granted
        if (!locationPermissionState.allPermissionsGranted) {
            locationPermissionState.launchMultiplePermissionRequest()
        }
    }

    if (showLoginDialog) {
        com.moveup.semicolonltd.presentation.common.LoginDialog(
            onDismiss = { showLoginDialog = false },
            onLoginClick = { 
                showLoginDialog = false
                onNavigateToLogin() 
            },
            onSignUpClick = { 
                showLoginDialog = false
                onNavigateToSignUp() 
            }
        )
    }

    // Show full-screen shimmer on initial load (when both are loading)
    val isInitialLoading = nearbyMatchesState is UiState.Loading && nearbyPlaygroundsState is UiState.Loading
    
    if (isInitialLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundWhite)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header shimmer
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth().systemBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        com.moveup.semicolonltd.presentation.common.ShimmerBox(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            com.moveup.semicolonltd.presentation.common.ShimmerBox(
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            com.moveup.semicolonltd.presentation.common.ShimmerBox(
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }
                
                // Games shimmer
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Column(modifier = Modifier.fillMaxWidth()) {
                        repeat(2) {
                            com.moveup.semicolonltd.presentation.common.GameCardShimmer()
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
                
                // Playgrounds shimmer
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    com.moveup.semicolonltd.presentation.common.PlaygroundCarouselShimmer()
                }
            }
        }
        return
    }


    Scaffold(
        containerColor = BackgroundWhite,
        bottomBar = { 
            com.moveup.semicolonltd.presentation.common.HomeBottomNavigation(
                currentRoute = "home",
                onHomeClick = {}, // Already on home
                onProfileClick = {
                    if (isGuest) {
                        showLoginDialog = true
                    } else {
                        onNavigateToProfile(userName ?: "Player", userProfileImage)
                    }
                },
                onMatchesClick = onNavigateToMatches,
                onSearchClick = onNavigateToSearch,
                onWalletClick = onNavigateToWallet,
                isSearchEnabled = true,
                isMatchesEnabled = true,
                isWalletEnabled = true,
                isProfileEnabled = true
            ) 
        }
        ) { paddingValues ->
            val pullRefreshState = rememberPullToRefreshState()

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refresh() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                state = pullRefreshState
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // 1. Top Header
                    item {
                        TopHeaderSection(
                            isGuest = isGuest,
                            onAddClick = {
                                if (isGuest) {
                                    showLoginDialog = true
                                } else {
                                    onNavigateToAddMatch()
                                }
                            },
                            onProfileClick = {
                                if (isGuest) {
                                    showLoginDialog = true
                                } else {
                                    onNavigateToProfile(userName ?: "Player", userProfileImage)
                                }
                            },
                            viewModel = viewModel,
                            onNotificationsClick = onNavigateToNotifications
                        )
                    }

                    // 2. Filter Chips
                    // FilterSection()

                    // 3. Upcoming Match Banner
                    if (!isGuest) {
                        item {
                            UpcomingMatchSection(
                                match = upcomingMatch,
                                onMatchClick = { matchId ->
                                    onNavigateToMatchDetails(matchId)
                                }
                            )
                        }
                    }

                    // 4. Games Nearby Header & List
                        item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.games_nearby_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextBlack
                            )
                            Text(
                                text = stringResource(R.string.see_more),
                                style = MaterialTheme.typography.labelLarge,
                                color = PrimaryBlue,
                                modifier = Modifier.clickable { onNavigateToAllMatches() }
                            )
                        }
                    }

                    // Nearby Games Content
                    when (val state = nearbyMatchesState) {
                        UiState.Loading, UiState.Idle -> {
                            item {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    repeat(2) {
                                        com.moveup.semicolonltd.presentation.common.GameCardShimmer()
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }
                                }
                            }
                        }
                        is UiState.Success -> {
                            val matches = (nearbyMatchesState as UiState.Success).data
                            items(matches.size) { index ->
                                val match = matches[index]
                                GameCardItem(
                                    date = match.date,
                                    time = match.startTime,
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                    gameId = match.id.toString(),
                                    title = match.name,
                                    hostName = "${match.organizer.firstName} ${match.organizer.lastName}",
                                    distance = match.distance?.let { String.format("%.1f Km", it / 1000) } ?: "N/A",
                                    players = "${match.playersCount}/${match.playersPerSide * 2}",
                                    price = "$${match.price}",
                                    imageUrl = match.playground.image,
                                    onClaimSpot = onNavigateToMatchDetails
                                )
                                if (index < matches.size - 1) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }
                        is UiState.Error -> {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = stringResource(R.string.error_load_nearby_games),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = TextGray
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = { viewModel.loadNearbyMatches() },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                                        ) {
                                            Text(stringResource(R.string.action_retry))
                                        }
                                    }
                                }
                            }
                        }

                    }

                    // 5. Featured Playgrounds
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.featured_playgrounds_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextBlack
                            )
                            Text(
                                text = stringResource(R.string.see_more),
                                style = MaterialTheme.typography.labelLarge,
                                color = PrimaryBlue,
                                modifier = Modifier.clickable { onNavigateToAllPlaygrounds() }
                            )

                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Featured Playgrounds Content
                    when (val state = nearbyPlaygroundsState) {
                        UiState.Loading, UiState.Idle -> {
                            item {
                                com.moveup.semicolonltd.presentation.common.PlaygroundCarouselShimmer()
                            }
                        }
                        is UiState.Success -> {
                            val playgrounds = state.data
                            item {
                                if (playgrounds.isNotEmpty()) {
                                    FeaturedListCarousel(
                                        playgrounds = playgrounds,
                                        onPlaygroundClick = onNavigateToPlaygroundDetails
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.no_playgrounds_found),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = TextGray
                                        )
                                    }
                                }
                            }
                        }
                        is UiState.Error -> {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = stringResource(R.string.error_load_playgrounds),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = TextGray
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = { viewModel.loadNearbyPlaygrounds() },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                                        ) {
                                            Text(stringResource(R.string.action_retry))
                                        }
                                    }
                                }
                            }
                        }

                    }
                    
                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                } 
            }
        }
    }

// --- 1. HEADER SECTION ---
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalPermissionsApi::class)
@Composable
fun TopHeaderSection(
    isGuest: Boolean = false,
    onAddClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    viewModel: PlayerHomeViewModel,
    onNotificationsClick: () -> Unit = {}
) {
    val userProfileImage by viewModel.userProfileImage.collectAsState()
    val isProfileLoading by viewModel.isProfileLoading.collectAsState()
    val userName by viewModel.userName.collectAsState()
    // Request location permission
    val locationPermissionState = rememberMultiplePermissionsState(
        permissions = listOf(
            android.Manifest.permission.ACCESS_FINE_LOCATION,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Profile Image (Clickable)
        val sharedTransitionScope = LocalSharedTransitionScope.current
        val animatedVisibilityScope = LocalNavAnimatedVisibilityScope.current
        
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
                    when {
                        isProfileLoading -> {
                            com.moveup.semicolonltd.presentation.common.ShimmerBox(
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        !isGuest && !userProfileImage.isNullOrEmpty() -> {
                            coil.compose.SubcomposeAsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(userProfileImage)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Profile",
                                contentScale = ContentScale.Crop,
                                loading = {
                                    com.moveup.semicolonltd.presentation.common.ShimmerBox(
                                        modifier = Modifier.fillMaxSize()
                                    )
                                },
                                error = {
                                    Image(
                                        painter = painterResource(R.drawable.profileguest),
                                        contentDescription = stringResource(R.string.content_desc_profile),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                },
                                modifier = Modifier.clickable { onProfileClick() }
                            )
                        }
                        else -> {
                            Image(
                                painter = painterResource(id = if (isGuest) R.drawable.profileguest else R.drawable.profileguest),
                                contentDescription = stringResource(R.string.content_desc_profile),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.clickable { onProfileClick() }
                            )
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
            ) {
                when {
                    isProfileLoading -> {
                        com.moveup.semicolonltd.presentation.common.ShimmerBox(
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    !isGuest && !userProfileImage.isNullOrEmpty() -> {
                        coil.compose.SubcomposeAsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(userProfileImage)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { onProfileClick() },
                            loading = {
                                com.moveup.semicolonltd.presentation.common.ShimmerBox(
                                    modifier = Modifier.fillMaxSize()
                                )
                            },
                            error = {
                                Image(
                                    painter = painterResource(R.drawable.profileofplayer),
                                    contentDescription = "Profile",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        )
                    }
                    else -> {
                        Image(
                            painter = painterResource(id = if (isGuest) R.drawable.profileguest else R.drawable.profileofplayer),
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { onProfileClick() }
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))

        // Greeting
        Column(modifier = Modifier.weight(1f)) {
            if (isProfileLoading && !isGuest) {
                com.moveup.semicolonltd.presentation.common.ShimmerBox(
                    modifier = Modifier
                        .width(120.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            } else {
                Text(
                    text = if (isGuest) {
                        stringResource(R.string.hello_guest)
                    } else {
                        stringResource(R.string.hello_user, userName?.substringBefore(" ") ?: stringResource(R.string.player_default_name))
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = TextBlack
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.ready_to_join_message),
                style = MaterialTheme.typography.bodySmall,
                color = TextGray
            )
        }

        // Actions
        // Actions
        // Actions
        IconButton(onClick = onAddClick) {
            Icon(
                imageVector = Icons.Default.AddCircleOutline,
                contentDescription = stringResource(R.string.action_add),
                tint = TextBlack,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        
        if (!isGuest) {
            IconButton(onClick = onNotificationsClick) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = stringResource(R.string.action_notifications),
                    tint = TextBlack,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

// --- 2. FILTER CHIPS ---
@Composable
fun FilterSection() {
    val filters = listOf(
        stringResource(R.string.filter_all),
        stringResource(R.string.filter_public),
        stringResource(R.string.filter_private),
        stringResource(R.string.filter_football),
        stringResource(R.string.filter_tennis)
    )
    var selectedFilter by remember { mutableStateOf(filters[0]) }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 24.dp)
    ) {
        items(filters) { filter ->
            val isSelected = filter == selectedFilter
            val bgColor = if (isSelected) PrimaryBlue else Color(0xffE9F4FF)
            val textColor = if (isSelected) Color.White else PrimaryBlue
            val borderColor = PrimaryBlue

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, borderColor, RoundedCornerShape(20.dp))
                    .background(bgColor)
                    .clickable { selectedFilter = filter }
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = filter,
                    color = textColor,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

// --- 3. UPCOMING MATCH BANNER ---
@Composable
fun UpcomingMatchSection(
    match: com.moveup.semicolonltd.domain.model.Match? = null,
    onMatchClick: (String) -> Unit = {}
) {
    if (match == null) return

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = stringResource(R.string.upcoming_match_title),
            style = MaterialTheme.typography.titleLarge,
            color = TextBlack,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        // Main container for the card + image pop-out effect
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp) // Total height including potential pop-out space
        ) {
            // The Card Container (Blue base + Yellow body)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(160.dp) // Card height
                    .clip(RoundedCornerShape(24.dp)) // Updated corner radius
                    .background(Color(0xFF007AFF)) // Blue base color
                    .clickable { onMatchClick(match.id.toString()) }
            ) {
                // Main Yellow Area with Content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFFF9B800)) // Yellow body color
                ) {
                    // Content Column
                    Column(
                        modifier = Modifier
                            .padding(start = 15.dp, top = 22.dp)
                            .fillMaxWidth(0.6f)
                    ) {
                        Spacer(modifier = Modifier.height(30.dp))
                        Text(
                            stringResource(R.string.ready_to_play),
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                           "#"+ match.name,
                            color = PrimaryBlue,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        


                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Button(
                            onClick = { onMatchClick(match.id.toString()) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                stringResource(R.string.view_details),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    // Date Ribbon
                    DateRibbonForUpcomming(modifier = Modifier.align(Alignment.TopStart).padding(start = 5.dp,end=5.dp), date = match.date, time = match.startTime)
                }

                // Thin Blue Bottom Strip
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
            }

            // Pop-out Image
            val rotation = rememberInfiniteTransition().animateFloat(
                initialValue = 0f,
                targetValue = 15f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
            Image(
                painter = painterResource(id = R.drawable.selectiontwofourx),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = -1f   // Flip horizontally
                        rotationZ = rotation.value
                    }
                    .align(Alignment.BottomEnd)
                    .fillMaxHeight()
            )
        }
    }
}

// --- 4. GAMES NEARBY CARD ---
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun GameCardItem(
    modifier: Modifier=Modifier,
    gameId: String,
    title: String,
    hostName: String,
    distance: String,
    players: String,
    price: String,
    imageRes: Int? = null,
    imageUrl: String? = null,
    date: String="",
    time: String="",
    onClaimSpot: (String) -> Unit = {}
) {

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(modifier = Modifier.height(150.dp).fillMaxWidth()) {
                val sharedTransitionScope = LocalSharedTransitionScope.current
                val animatedVisibilityScope = LocalNavAnimatedVisibilityScope.current
                
                if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                    with(sharedTransitionScope) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .sharedElement(
                                    rememberSharedContentState(key = "game_image_$gameId"),
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    boundsTransform = { _, _ ->
                                        androidx.compose.animation.core.tween(300)
                                    }
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.LightGray)
                        ) {
                            if (imageUrl != null && imageUrl != "http://move-up.gostcode.com/public/placeholders/user.png") {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(imageUrl)
                                        .placeholder(R.drawable.playgroundplaceholder)
                                        .error(R.drawable.noaviableplayground)
                                        .build(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = imageRes ?: R.drawable.noaviableplayground),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.LightGray)
                    ) {
                        if (imageUrl != null && imageUrl != "http://move-up.gostcode.com/public/placeholders/user.png") {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(imageUrl)
                                    .crossfade(true)
                                    .placeholder(R.drawable.noaviableplayground)
                                    .error(R.drawable.noaviableplayground)
                                    .build(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = imageRes ?: R.drawable.noaviableplayground),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
                
                DateRibbon(modifier = Modifier.align(Alignment.TopStart).padding(start = 5.dp), date =date , time = time)
                
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                ) {
                    Text(
                        stringResource(R.string.home_match_public),
                        color = PrimaryBlue,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                    Text(price, style = MaterialTheme.typography.titleMedium, color = CardYellow, fontWeight = FontWeight.Bold)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(             modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.size(14.dp), tint = TextGray)
                    Text(
                        hostName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGray,
                        modifier = Modifier.padding(start=4.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(14.dp), tint = TextGray)
                    Text(
                        distance,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGray,
                        modifier = Modifier.padding(start=4.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(Icons.Default.Groups, null, modifier = Modifier.size(14.dp), tint = TextGray)
                    Text(
                        players,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGray,
                        modifier = Modifier.padding(start=4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onClaimSpot(gameId) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.football),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        color = Color.White,
                        text = stringResource(R.string.home_claim_spot),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}



// --- HELPERS ---

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = TextBlack,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
    )
}
@Composable
fun DateRibbonForUpcomming(modifier: Modifier = Modifier,date:String,time:String) {
    Log.d("DateRibbon", "Date: $date, Time: $time")
    // Parse Date: "2025-12-27 00:00:00" -> "27 Dec"
    val displayDate = try {
        val cleanDate = date.split(" ")[0]
        val parser = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val formatter = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
        parser.parse(cleanDate)?.let { formatter.format(it) } ?: date
    } catch (e: Exception) {
        date
    }

    // Parse Time: "03:00:00" or "2025-12-27 03:00:00" -> "03:00"
    val displayTime = try {
        val cleanTime = if (time.contains(" ")) time.split(" ")[1] else time
        val parser = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        val parserShort = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())

        var parsed = try { parser.parse(cleanTime) } catch(e: Exception) { null }
        if (parsed == null) {
            parsed = try { parserShort.parse(cleanTime) } catch(e: Exception) { null }
        }
        parsed?.let { formatter.format(it) } ?: time
    } catch (e: Exception) {
        time
    }

    Box (
        modifier = modifier.size(70.dp).padding(start = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            RibbonIcon()
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
        ) {
            Text(displayDate, style = MaterialTheme.typography.labelMedium, color = Color.Black)
            Spacer(modifier.height(5.dp))
            Text(displayTime, style = MaterialTheme.typography.labelSmall,color = Color.Black)
        }
    }
}
@Composable
fun DateRibbon(modifier: Modifier = Modifier,date:String,time:String) {
    Log.d("DateRibbon", "Date: $date, Time: $time")
    // Parse Date: "2025-12-27 00:00:00" -> "27 Dec"
    val displayDate = try {
        val cleanDate = date.split(" ")[0]
        val parser = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val formatter = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
        parser.parse(cleanDate)?.let { formatter.format(it) } ?: date
    } catch (e: Exception) {
         date
    }

    // Parse Time: "03:00:00" or "2025-12-27 03:00:00" -> "03:00"
    val displayTime = try {
        val cleanTime = if (time.contains(" ")) time.split(" ")[1] else time
        val parser = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        val parserShort = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        
        var parsed = try { parser.parse(cleanTime) } catch(e: Exception) { null }
        if (parsed == null) {
            parsed = try { parserShort.parse(cleanTime) } catch(e: Exception) { null }
        }
        parsed?.let { formatter.format(it) } ?: time
    } catch (e: Exception) {
        time
    }

    Box (
        modifier = modifier.size(70.dp).padding(start = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            RibbonIcon()
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text(displayDate, style = MaterialTheme.typography.labelMedium, color = Color.Black)
            Spacer(modifier.height(5.dp))
            Text(displayTime, style = MaterialTheme.typography.labelSmall,color = Color.Black)
        }
    }
}


@Preview
@Composable
fun PlayerHomePreview() {
    PlayerHomeScreen()
}



// 1. Create the Custom Shape Class
class RibbonShape(private val cutoutHeightRatio: Float = 0.25f) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            // 1. Start at Top-Left
            moveTo(0f, 0f)

            // 2. Draw line to Top-Right
            lineTo(size.width, 0f)

            // 3. Draw line to Bottom-Right
            lineTo(size.width, size.height)

            // 4. Draw line to the Bottom-Center "Notch" (The key part)
            // We go up from the bottom by the cutoutHeight
            val cutoutHeight = size.height * cutoutHeightRatio
            lineTo(size.width / 2f, size.height - cutoutHeight)

            // 5. Draw line to Bottom-Left
            lineTo(0f, size.height)

            // 6. Close the path back to Top-Left
            close()
        }
        return Outline.Generic(path)
    }
}

// 2. How to use it
@Composable
fun RibbonIcon() {
    // The specific yellow color from your image
    val RibbonYellow = Color(0xFFF8D07E)

    Box(
        modifier = Modifier
            .size(width = 60.dp, height = 80.dp) // Adjust size as needed
            .clip(RibbonShape(cutoutHeightRatio = 0.2f)) // Apply the shape
            .background(RibbonYellow) // Apply the color
    )
}

@Preview
@Composable
fun PreviewRibbon() {
    Box(
        modifier = Modifier
            .size(200.dp)
            .background(Color.White),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        RibbonIcon()
    }
}
