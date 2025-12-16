package com.example.moveup.presentation.match_details

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
    var showLoginDialog by remember { mutableStateOf(false) }
    
    // Load match details when screen opens
    LaunchedEffect(gameId) {
        viewModel.loadMatchDetails(gameId)
    }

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

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Match Details",      color = Color.Black ,          style = MaterialTheme.typography.headlineMedium,
                ) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                    }
                },
                actions = {
                    IconButton(onClick = { /* Share */ }) {
                        Icon(Icons.Default.Share,  tint = Color.Black,contentDescription = "Share")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            BottomJoinBar(onJoinClick = {
                if (isGuest) {
                    showLoginDialog = true
                } else {
                    onJoinMatchClick()
                }
            })
        },
        containerColor = Color.White
    ) { paddingValues ->
        when (val state = matchDetailsState) {
            is MatchDetailsUiState.Loading -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(5) {
                        com.example.moveup.presentation.common.GameCardShimmer()
                        Spacer(modifier = Modifier.height(16.dp))
                    }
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
    Column(
        modifier = Modifier
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .fillMaxSize()
    ) {
        // 1. Image Pager & Thumbnails
        ImageGallerySection(gameId = gameId, images = match.playground.images)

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
fun ImageGallerySection(gameId: String, images: List<String> = emptyList()) {
    val imageList = if (images.isNotEmpty()) images else listOf("placeholder")
    val pagerState = rememberPagerState(pageCount = { imageList.size })
    
    Column {
        // Main Image Pager
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(16.dp)) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val sharedTransitionScope = com.example.moveup.presentation.home.LocalSharedTransitionScope.current
                val animatedVisibilityScope = com.example.moveup.presentation.home.LocalNavAnimatedVisibilityScope.current
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                        with(sharedTransitionScope) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .sharedElement(
                                        rememberSharedContentState(key = "game_image_$gameId"),
                                        animatedVisibilityScope = animatedVisibilityScope
                                    )
                            ) {
                                if (images.isNotEmpty() && images[page].isNotEmpty() && images[page] != "placeholder") {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(images[page])
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(R.drawable.stauduim1), 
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
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (images.isNotEmpty() && images[page].isNotEmpty()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(images[page])
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.stauduim1), 
                                    contentScale = ContentScale.Crop, 
                                    contentDescription = "",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
            
            // Pager Indicators
            if (imageList.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(imageList.size) { iteration ->
                        val color = if (pagerState.currentPage == iteration) YellowAccent else Color.White.copy(alpha = 0.5f)
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(color)
                                .size(if (pagerState.currentPage == iteration) 8.dp else 6.dp)
                        )
                    }
                }
            }
        }

        // Thumbnails Row
        if (images.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                images.take(5).forEach { imageUrl ->
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray)
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(imageUrl)
                                .crossfade(true)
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
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val displayDateFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
    val dayFormat = SimpleDateFormat("EEEE", Locale.getDefault())
    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val displayTimeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    
    val parsedDate = try { dateFormat.parse(date.split(" ")[0]) } catch (e: Exception) { null }
    val displayDate = parsedDate?.let { displayDateFormat.format(it) } ?: "10 Mar"
    val dayName = parsedDate?.let { dayFormat.format(it) } ?: "Sunday"
    
    val startTimeDisplay = try {
        timeFormat.parse(startTime)?.let { displayTimeFormat.format(it) }
    } catch (e: Exception) { startTime }
    
    val endTimeDisplay = try {
        timeFormat.parse(endTime)?.let { displayTimeFormat.format(it) }
    } catch (e: Exception) { endTime }
    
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
        Box(modifier = Modifier.width(100.dp)) {
            players.take(4).forEachIndexed { i, player ->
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
    val text = about ?: "Join us for an exciting match! This is a competitive yet friendly environment where players can showcase their abilities and enjoy the beautiful game."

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
fun BottomJoinBar(onJoinClick: () -> Unit) {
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
                Text("$12", fontWeight = FontWeight.Bold, fontSize = 20.sp)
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
