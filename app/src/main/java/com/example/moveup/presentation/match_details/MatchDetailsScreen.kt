package com.example.moveup.presentation.match_details

import android.content.Context
import android.content.Intent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.moveup.R
import com.example.moveup.domain.model.Match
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
    onNavigateToSignUp: () -> Unit = {}
) {
    val matchDetailsState by viewModel.matchDetailsState.collectAsState()

    
    // Load match details when screen opens
    LaunchedEffect(gameId) {
        viewModel.loadMatchDetails(gameId)
    }



    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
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
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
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
                onJoinMatchClick()
            })
        },
        containerColor = Color.White
    ) { paddingValues ->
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
                    paddingValues = paddingValues
                )
            }
            is MatchDetailsUiState.Error -> {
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
    paddingValues: PaddingValues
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
    // State for full screen viewers
    var showFullScreenImage by remember { mutableStateOf(false) }
    var showFullScreenVideo by remember { mutableStateOf(false) }

    // If media changes (e.g. data reload), update selectedMedia
    LaunchedEffect(match.playground.media) {
        if (selectedMedia == null && playgroundMedia.isNotEmpty()) {
            selectedMedia = playgroundMedia.first()
        }
    }

    // Show full-screen image viewer
    if (showFullScreenImage) {
        FullScreenImageViewer(
            images = playgroundMedia.filter { it.type == "image" }.map { it.url },
            initialIndex = selectedMediaIndex,
            onDismiss = { showFullScreenImage = false }
        )
    }
    
    // Show full-screen video viewer
    if (showFullScreenVideo && selectedMedia != null) {
        FullScreenVideoViewer(
            videoUrl = selectedMedia!!.url,
            onDismiss = { showFullScreenVideo = false }
        )
    }

    Column(
        modifier = Modifier
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .fillMaxSize()
    ) {
        // 1. Image/Media Gallery Section
        MediaGallerySection(
            media = selectedMedia,
            gameId = gameId,
            allMedia = playgroundMedia,
            onMediaClick = {
                // Open appropriate viewer based on media type
                if (selectedMedia?.type == "video") {
                    showFullScreenVideo = true
                } else {
                    showFullScreenImage = true
                }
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
            )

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
                hasArrow = true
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

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun MediaGallerySection(
    media: com.example.moveup.domain.model.Media?,
    gameId: String,
    allMedia: List<com.example.moveup.domain.model.Media> = emptyList(),
    onMediaClick: () -> Unit = {},
    onThumbnailClick: (Int, com.example.moveup.domain.model.Media) -> Unit = { _, _ -> }
) {
    
    Column {
        // Main Media Display
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(280.dp) // Increased height for better video controls visibility
            .padding(16.dp)) {
                
            val sharedTransitionScope = com.example.moveup.presentation.home.LocalSharedTransitionScope.current
            val animatedVisibilityScope = com.example.moveup.presentation.home.LocalNavAnimatedVisibilityScope.current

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
                            .background(Color.Black) // Changed to Black for better video viewing experience
                            // Removed .clickable to allow video controls to work
                    ) {
                        com.example.moveup.presentation.common.MediaDisplay(
                            media = media,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            onImageClick = { if (media?.type == "image") onMediaClick() }
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxSize()
                    // Removed .clickable to allow video controls to work
                ) {
                    com.example.moveup.presentation.common.MediaDisplay(
                        media = media,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        onImageClick = { if (media?.type == "image") onMediaClick() }
                    )
                }
            }
        }

        // Thumbnails Row for all media
        if (allMedia.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                allMedia.forEachIndexed { index, mediaItem ->
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray)
                            .clickable { onThumbnailClick(index, mediaItem) }
                    ) {
                        // Show thumbnail preview, not full video player
                        com.example.moveup.presentation.common.MediaThumbnail(
                            media = mediaItem,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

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
                
            val sharedTransitionScope = com.example.moveup.presentation.home.LocalSharedTransitionScope.current
            val animatedVisibilityScope = com.example.moveup.presentation.home.LocalNavAnimatedVisibilityScope.current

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
    players: List<com.example.moveup.domain.model.Player> = emptyList()
) {
    val totalSlots = playersPerSide * 2
    val spotsLeft = totalSlots - playersCount
    
    Row(
        modifier = Modifier.fillMaxWidth(),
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

    Column {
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
    hasArrow: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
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
@Composable
fun FullScreenImageViewer(
    images: List<String>,
    initialIndex: Int = 0,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true
        )
    ) {
        // Pager state for swipeable images
        val pagerState = rememberPagerState(
            initialPage = initialIndex,
            pageCount = { images.size }
        )
        
        // Coroutine scope for animations
        val scope = rememberCoroutineScope()
        
        // Track zoom/pan per page
        val scaleStates = remember { mutableStateMapOf<Int, Float>() }
        val offsetStates = remember { mutableStateMapOf<Int, androidx.compose.ui.geometry.Offset>() }
        
        // Get current page states
        val currentPage = pagerState.currentPage
        val scale = scaleStates[currentPage] ?: 1f
        val offset = offsetStates[currentPage] ?: androidx.compose.ui.geometry.Offset.Zero

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // HorizontalPager for swipeable images
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                userScrollEnabled = scale <= 1f // Disable swipe when zoomed
            ) { page ->
                val pageScale = scaleStates[page] ?: 1f
                val pageOffset = offsetStates[page] ?: androidx.compose.ui.geometry.Offset.Zero
                
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(images.getOrNull(page) ?: "")
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(page) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = maxOf(1f, minOf(pageScale * zoom, 5f))
                                scaleStates[page] = newScale
                                
                                val maxX = (size.width * (newScale - 1)) / 2
                                val maxY = (size.height * (newScale - 1)) / 2
                                val newOffset = pageOffset + pan
                                offsetStates[page] = androidx.compose.ui.geometry.Offset(
                                    x = newOffset.x.coerceIn(-maxX, maxX),
                                    y = newOffset.y.coerceIn(-maxY, maxY)
                                )
                            }
                        }
                        .graphicsLayer(
                            scaleX = pageScale,
                            scaleY = pageScale,
                            translationX = pageOffset.x,
                            translationY = pageOffset.y
                        ),
                    contentScale = ContentScale.Fit
                )
            }
            
            // Close Button
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .statusBarsPadding()
                    .zIndex(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White
                )
            }
            
            // Thumbnail Slider at Bottom
            if (images.size > 1) {
                val thumbnailScrollState = rememberScrollState()
                
                // Get screen width for centering
                val configuration = androidx.compose.ui.platform.LocalConfiguration.current
                val density = androidx.compose.ui.platform.LocalDensity.current
                
                // Auto-scroll thumbnail to center on current page
                LaunchedEffect(currentPage) {
                    val screenWidth = with(density) { configuration.screenWidthDp.dp.toPx() }
                    val thumbnailWidth = with(density) { (60.dp + 12.dp).toPx() } // thumbnail size + spacing
                    val targetScroll = (currentPage * thumbnailWidth - screenWidth / 2 + thumbnailWidth / 2).toInt()
                    thumbnailScrollState.animateScrollTo(targetScroll.coerceAtLeast(0))
                }
                
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .horizontalScroll(thumbnailScrollState)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp)
                        .navigationBarsPadding(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    images.forEachIndexed { index, imageUrl ->
                        val isSelected = index == currentPage
                        val validUrl = if (imageUrl == "http://move-up.gostcode.com/public/placeholders/user.png") null else imageUrl
                        
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) PrimaryBlue else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .background(Color.DarkGray)
                                .clickable {
                                    // Reset zoom when clicking thumbnail
                                    scaleStates[index] = 1f
                                    offsetStates[index] = androidx.compose.ui.geometry.Offset.Zero
                                    scope.launch {
                                        pagerState.animateScrollToPage(index)
                                    }
                                }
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
