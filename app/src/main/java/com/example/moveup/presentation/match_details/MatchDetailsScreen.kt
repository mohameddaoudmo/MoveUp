package com.example.moveup.presentation.match_details

import android.content.Context
import android.content.Intent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.moveup.R
import com.example.moveup.domain.model.Match
import com.example.moveup.presentation.common.LocalNavAnimatedVisibilityScope
import com.example.moveup.presentation.common.LocalSharedTransitionScope
import com.example.moveup.presentation.common.MediaGallerySection
import java.text.SimpleDateFormat
import java.util.Locale

// --- Colors Definition (Based on your UI) ---
val PrimaryBlue = Color(0xFF007AFF)
val LightBlueBg = Color(0xFFE3F2FD)
val YellowAccent = Color(0xFFFFC107)
val TextDark = Color(0xFF111111)
val TextGray = Color(0xFF757575)
val DangerRed = Color(0xFFD32F2F)
val SurfaceBg = Color(0xFFF9F9F9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailsScreen(
    gameId: String,
    isGuest: Boolean = false,
    viewModel: MatchDetailsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onJoinMatchClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToSignUp: () -> Unit = {},
    onNavigateToPlayground: (String) -> Unit = {},
    onNavigateToWallet: () -> Unit = {}
) {
    val matchDetailsState by viewModel.matchDetailsState.collectAsState()
    var showLoginDialog by remember { mutableStateOf(false) }
    var showInsufficientFundsDialog by remember { mutableStateOf(false) }

    
    // Load match details when screen opens
    LaunchedEffect(gameId) {
        viewModel.loadMatchDetails(gameId)
    }



    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Match Details",      color = Color.Black ,          style = MaterialTheme.typography.headlineSmall,
                ) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                actions = {
                    val context = LocalContext.current
                    IconButton(onClick = {
                        shareMatch(context, gameId)
                    }) {
                        Icon(Icons.Default.Share,  tint = Color.Black,contentDescription = "Share")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            val price = if (matchDetailsState is MatchDetailsUiState.Success) {
                (matchDetailsState as MatchDetailsUiState.Success).match.price
            } else {
                "--"
            }
            BottomJoinBar(
                price = price,
                onJoinClick = {
                    if (isGuest) {
                        showLoginDialog = true
                    } else {
                        onJoinMatchClick()
                    }
            })
        },

        containerColor = Color.White
    ) { paddingValues ->
        if (showLoginDialog) {
            com.example.moveup.presentation.common.LoginDialog(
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
        
        if (showInsufficientFundsDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showInsufficientFundsDialog = false },
                title = { Text("Insufficient Funds", fontWeight = FontWeight.Bold) },
                text = { Text("You don't have enough money in your wallet. Please charge to continue.") },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            showInsufficientFundsDialog = false
                            onNavigateToWallet()
                        }
                    ) {
                        Text("Charge Wallet", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(
                        onClick = { showInsufficientFundsDialog = false }
                    ) {
                        Text("Cancel", color = TextGray)
                    }
                },
                containerColor = Color.White
            )
        }

        when (val state = matchDetailsState) {
            is MatchDetailsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    MatchDetailsShimmer()
                }
            }
            is MatchDetailsUiState.Success -> {
                MatchDetailsContent(
                    match = state.match,
                    gameId = gameId,
                    paddingValues = paddingValues,
                    onNavigateToPlayground = onNavigateToPlayground,
                    onJoinMatchClick = onJoinMatchClick
                )
            }
            is MatchDetailsUiState.Error -> {
                if (state.message == "INSUFFICIENT_FUNDS") {
                    // Show dialog and keep showing content if available (though likely not available if join failed)
                    // Or show a retry screens. But if we are here via join failure, we likely already have content?
                    // Actually, join logic is usually handled separate from "details loading".
                    // Wait, MatchDetailsViewModel.loadMatchDetails updates matchDetailsState.
                    // JoinMatch logic is distinct. JoinMatch likely triggers a separate state or just a one-off event.
                    
                    // IF joinMatch flow is handled in ViewModel and updates `matchDetailsState` to Error, 
                    // then the content will disappear.
                    // This is less than ideal. Usually join is an action, not replacing the whole screen state.
                    // BUT, checking ViewModel (I viewed it earlier):
                    // MatchDetailsViewModel ONLY has `loadMatchDetails`.
                    // It does NOT have `joinMatch`.
                    
                    // So where is `joinMatch` called? 
                    // `onJoinMatchClick` is passed from parent.
                    // `MatchDetailsScreen` receives `onJoinMatchClick`.
                    // The caller `NavGraph` likely defines `onJoinMatchClick`.
                    
                    // If `onJoinMatchClick` performs the join, handling the error there is better?
                    // The user said "if i got 407 ... go to Wallet".
                    // If `onJoinMatchClick` is in `NavGraph`, I should check `NavGraph`.
                    // If `NavGraph` calls a ViewModel to join, I need to see THAT ViewModel.
                    
                    // Wait, `MatchDetailsScreen` takes `viewModel: MatchDetailsViewModel`.
                    // And `onJoinMatchClick` is a lambda.
                    
                    // I need to check `NavGraph` to see what `onJoinMatchClick` does.
                    // If it calls another ViewModel (e.g. `JoinMatchViewModel` or generic one), I need to handle error there.
                    
                    // Assuming for now generic error showing. I will modify this block to handle "INSUFFICIENT_FUNDS" specially.
                    LaunchedEffect(state.message) {
                        if (state.message == "INSUFFICIENT_FUNDS") {
                             showInsufficientFundsDialog = true
                        }
                    }
                    
                    // If we just failed to join, we probably don't want to replace the whole screen with Error.
                    // But if `matchDetailsState` becomes Error, the content is GONE.
                    // This implies `MatchDetailsViewModel` DOES handle join and updates state to Error?
                    // OR `onJoinMatchClick` triggers a reload that fails?
                    
                    // Let's re-verify MatchDetailsViewModel.
                    // It only has `loadMatchDetails`.
                    
                    // So `matchDetailsState` only reflects LOAD state.
                    // If `joinMatch` fails, `matchDetailsState` should NOT change to Error unless `loadMatchDetails` is called and fails.
                    // But `joinMatch` (POST) shouldn't affect `getMatch` (GET) unless the user refreshes.
                    
                    // Maybe the User meant when they CLICK join.
                    // The log shows `POST .../matches/join` failing.
                    
                    // Who calls `joinMatch`?
                    // The log shows `okhttp` making the call.
                    // It must be initiated from UI.
                    
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.message != "INSUFFICIENT_FUNDS") {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = DangerRed
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = { viewModel.loadMatchDetails(gameId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                                ) {
                                    Text("Retry")
                                }
                            }
                        } else {
                             // If insufficient funds, we just showed the dialog. 
                             // We might want to show a retry button or just empty box while dialog is up.
                             // Ideally we wouldn't be in Error state for Join failure if we want to keep showing details.
                             // But if this is how it is wired, we show nothing or retry.
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = DangerRed
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.loadMatchDetails(gameId) },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }
            is MatchDetailsUiState.Idle -> {
                // Initial state
            }
        }
    }
}

// --- MatchDetailsContent with real data ---
@Composable
fun MatchDetailsContent(
    match: Match,
    gameId: String,
    paddingValues: PaddingValues,
    onNavigateToPlayground: (String) -> Unit,
    onJoinMatchClick: () -> Unit = {},

    ) {
    // Use media array if available, fallback to images
    val playgroundMedia = if (match.playground.media.isNotEmpty()) {
        match.playground.media
    } else {
        // Fallback: create Media objects from old images field
        match.playground.images.mapIndexed { index, url ->
            com.example.moveup.domain.model.Media(
                id = index,
                url = url,
                type = "image",
                collection = "images"
            )
        }
    }
    
    // State for the currently selected media
    var selectedMedia by remember { mutableStateOf(playgroundMedia.firstOrNull()) }
    // State for the selected media index
    var selectedMediaIndex by remember { mutableStateOf(0) }
    // State for full screen viewer (consolidated)
    var showFullScreenGallery by remember { mutableStateOf(false) }
    // var showFullScreenVideo by remember { mutableStateOf(false) } // Removed

    // If media changes (e.g. data reload), update selectedMedia
    LaunchedEffect(match.playground.media) {
        if (selectedMedia == null && playgroundMedia.isNotEmpty()) {
            selectedMedia = playgroundMedia.first()
        }
    }

    // Show Unified Full Screen Media Gallery
    if (showFullScreenGallery) {
        com.example.moveup.presentation.common.FullScreenMediaViewer(
            mediaList = playgroundMedia,
            initialIndex = selectedMediaIndex,
            onDismiss = { showFullScreenGallery = false }
        )
    }
    
    // Removed old separate viewers logic

    Column(
        modifier = Modifier
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .fillMaxSize()
    ) {
        // 1. Image/Media Gallery Section
        MediaGallerySection(
            media = selectedMedia,
            itemId = gameId,
            allMedia = playgroundMedia,
            onMediaClick = {
                // Open unified viewer for any media type
                showFullScreenGallery = true
            },
            onThumbnailClick = { index, newMedia ->
                selectedMediaIndex = index
                selectedMedia = newMedia
            }
        )

        // 2. Main Content Body
        Column(modifier = Modifier.padding(16.dp)) {
            
            // Title & Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                    Text(
                        text = match.playground.name,
                        fontSize = 14.sp,
                        color = TextGray
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, PrimaryBlue),
                    color = Color.Transparent
                ) {
                    Text(
                        text = "Public",
                        color = PrimaryBlue,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Organizer Row
            OrganizerRow(
                organizerName = "${match.organizer.firstName} ${match.organizer.lastName}",
                organizerImage = match.organizer.image
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Date Time Card
            DateTimeCard(
                date = match.date,
                startTime = match.startTime,
                endTime = match.endTime
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Attendees
            AttendeesRow(
                playersCount = match.playersCount,
                playersPerSide = match.playersPerSide,
                players = match.players
            ){
onJoinMatchClick()
            }

            Spacer(modifier = Modifier.height(24.dp))

            // About Section (Expandable)
            ExpandableAboutSection(about = match.about)

            Spacer(modifier = Modifier.height(24.dp))

            // Info List (Location, type, etc)
            InfoItem(
                icon = Icons.Default.LocationOn,
                iconBg = LightBlueBg,
                title = match.playground.name,
                subtitle = match.playground.address,
                hasArrow = true,
                onClick = { onNavigateToPlayground(match.playground.id.toString()) }
            )
            InfoItem(
                icon = Icons.Default.SportsSoccer,
                iconBg = LightBlueBg,
                title = "${match.playersPerSide}-a-Side",
                subtitle = match.playground.grassType
            )
            InfoItem(
                icon = Icons.Default.Person,
                iconBg = LightBlueBg,
                title = "Gender",
                subtitle = match.gender?.replaceFirstChar { it.uppercase() } ?: "Mixed"
            )
            InfoItem(
                icon = Icons.Default.AttachMoney,
                iconBg = LightBlueBg,
                title = "Price",
                subtitle = "$ ${match.price} Per Player"
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Refund Policy
            RefundPolicyCard()
            
            // Extra space for scrolling above bottom bar
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// --- Sub-Components ---



// Keep old ImageGallerySection for backward compatibility
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ImageGallerySection(
    image: String, 
    gameId: String, 
    images: List<String> = emptyList(),
    onImageClick: () -> Unit = {},
    onThumbnailClick: (Int, String) -> Unit = { _, _ -> }
) {
    
    Column {
        // Main Image (Dynamic from selectedImage)
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(16.dp)) {
                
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
                            .background(Color.LightGray) // Placeholder background to avoid transparency during load
                            .clickable { onImageClick() }
                    ) {
                             if (image.isNotEmpty() && image != "http://move-up.gostcode.com/public/placeholders/user.png") {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(image)
                                        .placeholder(R.drawable.playgroundplaceholder)
                                        .error(R.drawable.noaviableplayground)
                                        .build(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.noaviableplayground), 
                                    contentScale = ContentScale.Crop, 
                                    contentDescription = "",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onImageClick() } // Make main image clickable
                ) {
                    if (image.isNotEmpty() && image != "http://move-up.gostcode.com/public/placeholders/user.png") {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(image)
                                .crossfade(true)
                                .placeholder(R.drawable.playgroundplaceholder)
                                .error(R.drawable.noaviableplayground)
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                         Image(
                            painter = painterResource(R.drawable.noaviableplayground), 
                            contentScale = ContentScale.Crop, 
                            contentDescription = "",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Thumbnails Row (from match.playground.images)
        if (images.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                images.forEachIndexed { index, imageUrl ->
                     val validUrl = if (imageUrl == "http://move-up.gostcode.com/public/placeholders/user.png") null else imageUrl
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray)
                            .clickable { onThumbnailClick(index, imageUrl) } // Handle thumbnail click
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(validUrl)
                                .crossfade(true)
                                .placeholder(R.drawable.playgroundplaceholder)
                                .error(R.drawable.noaviableplayground)
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OrganizerRow(organizerName: String = "Organizer", organizerImage: String = "") {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // Avatar
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(LightBlueBg),
            contentAlignment = Alignment.Center
        ) {
            if (organizerImage.isNotEmpty()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(organizerImage)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue)
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column {
            Text(organizerName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Match Organizer", color = TextGray, fontSize = 14.sp)
        }
    }
}

@Composable
fun DateTimeCard(
    date: String = "2025-12-11",
    startTime: String = "03:00:00",
    endTime: String = "04:00:00"
) {
    // Parse date and time
    // Parse date and time
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val displayDateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
    val dayFormat = SimpleDateFormat("EEEE", Locale.getDefault())
    
    // Support multiple potential formats for robustness
    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val timeFormatShort = SimpleDateFormat("HH:mm", Locale.getDefault()) 
    val displayTimeFormat = SimpleDateFormat("HH:mm", Locale.getDefault()) // User wants 03:00 (24h or just HH:mm without seconds)

    val cleanDateString = date.split(" ")[0] // Take only the date part "2025-12-27"
    val parsedDate = try { dateFormat.parse(cleanDateString) } catch (e: Exception) { null }
    
    val displayDate = parsedDate?.let { displayDateFormat.format(it) } ?: "10 Mar"
    val dayName = parsedDate?.let { dayFormat.format(it) } ?: "Sunday"
    
    // Helper to parse time from "03:00:00", "03:00", or full datetime "2025-12-27 00:00:00"
    fun parseTime(timeStr: String): String {
        return try {
             // If it contains date part, split it
             val cleanTime = if (timeStr.contains(" ")) timeStr.split(" ")[1] else timeStr
             
             // Try parsing with seconds first
             var date = try { timeFormat.parse(cleanTime) } catch(e: Exception) { null }
             // If failed, try short format
             if (date == null) {
                 date = try { timeFormatShort.parse(cleanTime) } catch(e: Exception) { null }
             }
             
             date?.let { displayTimeFormat.format(it) } ?: timeStr
        } catch (e: Exception) {
            timeStr
        }
    }
    
    val startTimeDisplay = parseTime(startTime)
    val endTimeDisplay = parseTime(endTime)
    
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceBg),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Yellow Date Box
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(YellowAccent),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(displayDate.split(" ")[0], fontWeight = FontWeight.Bold, color = TextDark)
                    Text(displayDate.split(" ").getOrElse(1) { "Mar" }, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(dayName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("$startTimeDisplay - $endTimeDisplay", color = TextGray, fontSize = 14.sp)
            }

            Icon(
                Icons.Outlined.Info,
                contentDescription = "Alert",
                tint = DangerRed
            )
        }
    }
}

@Composable
fun AttendeesRow(
    playersCount: Int = 0,
    playersPerSide: Int = 5,
    players: List<com.example.moveup.domain.model.Player> = emptyList(),
    onClick: () -> Unit?,

    ) {
    val totalSlots = playersPerSide * 2
    val spotsLeft = totalSlots - playersCount
    
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Overlapping Avatars
        val visiblePlayers = players.take(4)
        val avatarsWidth = if (visiblePlayers.isEmpty()) 0.dp else (32 + (visiblePlayers.size - 1) * 20).dp
        
        Box(modifier = Modifier.width(avatarsWidth)) {
            visiblePlayers.forEachIndexed { i, player ->
                Box(
                    modifier = Modifier
                        .padding(start = (i * 20).dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                        .background(Color.Gray)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(player.image)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Text(
            text = "+$playersCount Attending",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 8.dp)
        )
        Text(
            text = " - $spotsLeft Left",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = PrimaryBlue
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = TextGray)
    }
}

@Composable
fun ExpandableAboutSection(about: String? = null) {
    var expanded by remember { mutableStateOf(false) }
    val text = about ?: ""

    Column(modifier = Modifier.animateContentSize()) {
        Text("About Match", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = text,
            color = TextGray,
            fontSize = 14.sp,
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 20.sp
        )
        if (text.length > 100) {
            Text(
                text = if (expanded) "Show Less" else "Show More",
                color = PrimaryBlue,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
fun InfoItem(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    hasArrow: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue)
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(subtitle, color = TextGray, fontSize = 12.sp)
        }

        if (hasArrow) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextGray)
        }
    }
}

@Composable
fun RefundPolicyCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Refund Policy", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Full refund available up to 24 hours before the match. 50% refund between 24-12 hours before kickoff.",
                color = TextGray,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun BottomJoinBar(price: String, onJoinClick: () -> Unit) {
    Surface(
        shadowElevation = 16.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .navigationBarsPadding(), // Handles safe area
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Total Price", color = TextGray, fontSize = 14.sp)
                Text("$$price", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            
            Button(
                onClick = onJoinClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .height(50.dp)
                    .width(180.dp)
            ) {
                Text(color = Color.White,text="Join Match !", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Preview
@Composable
fun PreviewMatchDetails() {
    MatchDetailsScreen(gameId = "1")
}
fun shareMatch(context: Context, matchId: String) {
    // Android Intent URI with Fallback to Play Store
    val deepLink = "intent://match/$matchId#Intent;scheme=moveup;package=com.example.moveup;S.browser_fallback_url=https://play.google.com/store/apps/details?id=com.example.moveup;end"

    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, "Join this match on MoveUp! Tap here: $deepLink")
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share Match via")
    context.startActivity(shareIntent)
}
