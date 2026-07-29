package com.moveup.semicolonltd.presentation.profile


import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import com.moveup.semicolonltd.common.SvgImage
import com.moveup.semicolonltd.ui.theme.ChivoFontFamily
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.lazy.rememberLazyListState

import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.draw.drawWithContent

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import coil3.compose.rememberAsyncImagePainter
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource
import com.moveup.semicolonltd.presentation.common.LocalNavAnimatedVisibilityScope
import com.moveup.semicolonltd.presentation.common.LocalSharedTransitionScope

// --- Custom Colors ---
val BrandBlue = Color(0xFF007AFF)
val TextDark = Color.Black
val TextGray = Color(0xFF757575)
val SuccessGreen = Color(0xFF4CAF50) // For "Played" or "Approved"
val WarningYellow = Color(0xFFFFC107) // For Stars/Badges
val DangerRed = Color(0xFFFF5252)     // For "Cancelled"
val LightBlueBg = Color(0xFFE3F2FD)


@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun PlayerProfileScreen(
    name: String = "",
    profileImage: String? = null,
    onBackClick: () -> Unit = {},
    onNavigateToMatchDetails: (String) -> Unit = {},
    onNavigateToProfile: (Int, String, String?) -> Unit = { _, _, _ -> },
    userId: Int? = null,
    viewModel: ProfileViewModel = koinViewModel()
) {

    // Collect UI State
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val user = uiState.user
    val averageRating = uiState.averageRating

    LaunchedEffect(userId) {
        viewModel.init(userId)
    }

    // Use user data if available, otherwise fallback to params
    val currentName = user?.name?.ifEmpty { user.name } ?: name
    val currentImage = user?.image ?: profileImage
    val bio = user?.bio
    val gamesPlayed = user?.gamesPlayed ?: 0
    val reliability = user?.reliabilityScore ?: 100
    val postion = user?.location
    // Formatting Rating: limit to 1 decimal place if it has many decimals
    val formattedRating = averageRating?.let {
        try {
            val r = it.toDouble()
            if (r % 1.0 == 0.0) r.toInt().toString() else (kotlin.math.round(r * 10) / 10.0).toString()
        } catch (e: Exception) {
            it
        }
    } ?: "88" // Default fallback
    
    // Scroll State
    val listState = rememberLazyListState()
    
    // Show TopBar Profile when header is scrolled completely out of view
    val showTopBarProfile by remember {
        derivedStateOf {
            // The header is the second item (index 1) after the sticky tabs (index 0).
            // We want to show the top bar profile ONLY when the header is no longer visible.
            listState.firstVisibleItemIndex > 1
        }
    }

    // State for Main Tabs
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(Res.string.profile_tab_profile),
        stringResource(Res.string.profile_tab_activity),
        stringResource(Res.string.profile_tab_reviews)
    )

    // State for Activity Tab (Hoisted)
    var activitySelectedOption by remember { mutableStateOf("Upcoming") }

    // Show only shimmer when loading - no other UI elements
    if (uiState.isLoading) {
        Box(modifier = Modifier.fillMaxSize().statusBarsPadding().systemBarsPadding()) {
            ProfileShimmer()
        }
        return
    }

    Scaffold(
        modifier = Modifier.statusBarsPadding(),
        topBar = {
            // Custom Top Bar
            Box(modifier = Modifier.fillMaxWidth().background(Color.White)) {
                Row(
                    modifier = Modifier

                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.profile_back_desc),
                            tint = TextDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.profile_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        },
        containerColor = Color.White,
        contentColor = Color.Black
    ) { padding ->

        Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
            // Background Decoration
             Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                BrandBlue.copy(alpha = 0.05f),
                                Color.Transparent
                            )
                        )
                    )
            ) {}

            Image(
                painter = painterResource( Res.drawable.shape), 
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
                alpha = 0.15f 
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .padding(top = padding.calculateTopPadding())
                    .fillMaxSize()
            ) {
                stickyHeader {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.White.copy(alpha = 0.95f),
                        contentColor = BrandBlue,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = BrandBlue
                            )
                        }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = {
                                    Text(
                                        title,
                                        fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selectedTab == index) BrandBlue else TextGray
                                    )
                                }
                            )
                        }
                    }
                }

                // 2. Header Section (Avatar, Bio, Wave Background) - Now Second
                if(selectedTab!=   2 ){
                item {
                    ProfileHeader(
                        name = currentName, 
                        profileImage = currentImage,
                        bio = bio
                    )
                }}

                // 3. Tab Content
                // We use a background wrapper for the content area look if needed, 
                // but since items are direct children of LazyColumn, we can't easily wrap them all in a background Box 
                // unless we render them inside one 'item' which defeats the recycling purpose for lists.
                // However, given the design, the background applied to the parent Box (lines 101/150 in original) 
                // might be desired. The original used `Color(0xFFFAFAFA).copy(alpha = 0.95f)`.
                // We will apply this background to the items themselves or just accept the main background.
                // For simplicity and performance, we'll let them sit on the main white background or add a background modifier to the items.
                
                when (selectedTab) {
                    0 -> ProfileOverviewSection(
                        gamesPlayed = gamesPlayed,
                        postion =postion,
                        reliability = reliability,
                        user = user,
                        averageRating = formattedRating
                    )
                    1 -> ActivitySection(
                        selectedOption = activitySelectedOption,
                        onOptionSelected = { activitySelectedOption = it },
                        upcomingMatches = uiState.upcomingMatches,
                        playedMatches = uiState.playedMatches,
                        currency = uiState.currency,
                        onMatchClick = onNavigateToMatchDetails
                    )
                    2 -> ReviewsSection(
                        currentName, 
                        currentImage, 
                        formattedRating, 
                        user, 
                        uiState.reviews,
                        onUserClick = onNavigateToProfile
                    )
                }
                
                // Bottom padding to ensure content isn't cut off
                item { 
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

// --- Header Components ---

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProfileHeader(name: String, profileImage: String?, bio: String? = null) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp, top = 10.dp),
        contentAlignment = Alignment.Center
    ) {
//        // Background Wave Pattern (Simplified decoration)
//        Canvas(modifier = Modifier.matchParentSize()) {
//            val path = Path().apply {
//                moveTo(0f, 0f)
//                cubicTo(size.width * 0.1f, size.height * 0.5f, size.width * 0.9f, 0f, size.width, size.height * 0.8f)
//                lineTo(size.width, 0f)
//                close()
//            }
//            drawPath(
//                path = path,
//                brush = Brush.verticalGradient(
//                    colors = listOf(LightBlueBg.copy(alpha = 0.5f), Color.White)
//                )
//            )
//        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Avatar
            Box(contentAlignment = Alignment.BottomEnd)
            {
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
                            ) .size(100.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color.White, CircleShape)

                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(model = profileImage ?: Res.drawable.profileofplayer),
                                contentDescription = "Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                            )
                        }}
                } else {
                     if (profileImage != null) {
                        coil3.compose.AsyncImage(
                            model = profileImage,
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color.White, CircleShape)
                        )
                    } else {
                        Image(
                            painter = painterResource( Res.drawable.profileofplayer),
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color.White, CircleShape)
                                .background(Color.LightGray)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.headlineSmall,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = bio ?: "",
                textAlign = TextAlign.Center,
                color = TextGray,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            if (bio!=null) {

                Spacer(modifier = Modifier.height(16.dp))
            bio.let {
            // Gradient Line
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.3f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF007AFF), // BrandBlue
                                Color(0xFF00BCD4), // Cyan
                                Color(0xFF4CAF50), // Green
                                Color(0xFFFFEB3B), // Yellow
                                Color(0xFFFFA000)  // Amber
                            )
                        )
                    )
            )
        } }}
    }
}
@Composable
fun StatsCard(gamesPlayed: Int, reliability: Int) {
    // Define colors from your design
    val SuccessGreen = Color(0xFF22C55E) // Vivid Green
    val TextDark = Color(0xFF111111)
    val TextGray = Color(0xFF9CA3AF)
    val WarningYellow = Color(0xFFFFC107)

    // Animated progress value - starts at 0 and animates to 1.0 (100%)
    var targetProgress by remember { mutableStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(
            durationMillis = 1500, // 1.5 seconds animation
            easing = FastOutSlowInEasing
        ),
        label = "progress_animation"
    )

    // Trigger animation when composable is first displayed
    LaunchedEffect(Unit) {
        targetProgress = 1f // Animate to 100%
    }

    // Determine color based on progress (0.0 to 1.0)
    val animatedColor by animateColorAsState(
        targetValue = when {
            animatedProgress < 0.5f -> Color(0xFFFF5252) // Red
            animatedProgress < 0.8f -> Color(0xFFFFC107) // Yellow
            else -> Color(0xFF4CAF50) // Green
        },
        label = "progress_color"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        // Add a subtle border to match the "Card" look in the image
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp) // Padding for the whole internal content
                .fillMaxWidth()
        ) {
            // --- Top Section: Stats Split ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Column: Games Played
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SportsSoccer,
                            contentDescription = null,
                            tint = Color(0xFF3B82F6), // Blue Icon
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            stringResource(Res.string.profile_games_played),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGray
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("$gamesPlayed", style = MaterialTheme.typography.headlineMedium, color = TextDark)
                    Text(stringResource(Res.string.profile_this_season), style = MaterialTheme.typography.labelSmall, color = TextGray)
                }

                // Divider Line
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(50.dp) // Height of the divider
                        .background(Color(0xFFE5E7EB)) // Light Gray
                )

                // Right Column: Reliability
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 24.dp) // Push content away from divider
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents, // Trophy Icon
                            contentDescription = null,
                            tint = WarningYellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            stringResource(Res.string.profile_reliability),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGray
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("$reliability", style = MaterialTheme.typography.headlineMedium, color = animatedColor)
                        Text(stringResource(Res.string.profile_percent_sign), style = MaterialTheme.typography.titleMedium, color = animatedColor, modifier = Modifier.padding(bottom = 3.dp))
                    }
                    Text(stringResource(Res.string.profile_perfect_score), style = MaterialTheme.typography.labelSmall, color = TextGray)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Middle Section: Progress Bar with Animation ---
            val reliabilityProgress = reliability / 100f
            LinearProgressIndicator(
                progress = { animatedProgress * reliabilityProgress }, // Use animated value scaled by reliability
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp) // Thicker bar
                    .clip(RoundedCornerShape(10.dp)), // Rounded ends
                color = animatedColor,
                trackColor = Color(0xFFF3F4F6), // Very light gray track
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(8.dp))

            // --- Bottom Section: Labels ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("0%", style = MaterialTheme.typography.labelSmall, color = TextGray)
                Text(stringResource(Res.string.profile_excellent), style = MaterialTheme.typography.labelMedium, color = animatedColor)
                Text("100%", style = MaterialTheme.typography.labelSmall, color = TextGray)
            }
        }
    }
}
// --- TAB 1: Profile Overview ---

fun LazyListScope.ProfileOverviewSection(
    gamesPlayed: Int,
    postion: String?,
    reliability: Int,
    user: com.moveup.semicolonltd.domain.model.User?,
    averageRating: String?
) {
    item {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            StatsCard(gamesPlayed, reliability)


            Spacer(modifier = Modifier.height(24.dp))
            
            // --- NEW ABOUT SECTION ---
            Text(
                text = stringResource(Res.string.profile_about_title),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // 1. Self Ranking
            val ranking = user?.selfRanking?.let { "#$it / 10" } ?: "#7 / 10"
            AboutItem(
                icon = Icons.Default.EmojiEvents, 
                label = stringResource(Res.string.profile_self_ranking),
                value = ranking
            )
            
            Spacer(modifier = Modifier.height(12.dp))

            AboutItem(
                icon = Icons.Default.LocationOn, // Using LocationOn as a placeholder/closest for Position if no better icon
                label = stringResource(Res.string.profile_position),
                value = postion ?:""
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Average Rating
            val avg = averageRating?.let { "$it AVG" } ?: "88 AVG"
            AboutItem(
                icon = Icons.Default.Star, 
                label = stringResource(Res.string.profile_avg_rating),
                value = avg
            )
        }
    }
}

@Composable
fun AboutItem(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon Container (The light grey box)
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color(0xFFF3F4F6), shape = RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF4B5563), // Dark grey icon color
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Text Content
        Column {
            Text(
                text = label,
                fontSize = 14.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = value,
                fontSize = 16.sp,
                color = Color.Black,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// --- TAB 2: Activity ---

// --- TAB 2: Activity ---

fun LazyListScope.ActivitySection(
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    upcomingMatches: List<com.moveup.semicolonltd.domain.model.Match>,
    playedMatches: List<com.moveup.semicolonltd.domain.model.Match>,
    currency: String,
    onMatchClick: (String) -> Unit
) {
    item {
        // Custom Segmented Control
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .background(Color(0xFFF0F0F0), RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            TabButton(text = stringResource(Res.string.profile_matches_upcoming), isSelected = selectedOption == "Upcoming", modifier = Modifier.weight(1f)) {
                onOptionSelected("Upcoming")
            }
            TabButton(text = stringResource(Res.string.profile_matches_played), isSelected = selectedOption == "Played", modifier = Modifier.weight(1f)) {
                onOptionSelected("Played")
            }
        }
    }

    // Match Items
    val matches = if (selectedOption == "Upcoming") upcomingMatches else playedMatches
    
    if (matches.isEmpty()) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(Res.string.profile_no_matches),
                    color = TextGray,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    } else {
        items(count = matches.size) { index ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                MatchCard(
                    match = matches[index], 
                    currency = currency,
                    onViewDetailsClick = { onMatchClick(matches[index].id.toString()) }
                )
            }
        }
    }
}


@Composable
fun TabButton(text: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Color.White else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) TextDark else TextGray
        )
    }
}

@Composable
fun MatchCard(
    match: com.moveup.semicolonltd.domain.model.Match, 
    currency: String,
    onViewDetailsClick: () -> Unit = {}
) {
    val SuccessGreen = Color(0xFF22C55E)
    val DangerRed = Color(0xFFEF4444)
    val WarningYellow = Color(0xFFFFC107)
    val TextDark = Color(0xFF111111)
    val TextGray = Color(0xFF9CA3AF)

    val statusColor = when (match.status.lowercase()) {
        "open", "active" -> SuccessGreen
        "cancelled" -> DangerRed
        "full" -> WarningYellow
        else -> TextGray
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.name, 
                        style = MaterialTheme.typography.titleMedium, 
                        color = TextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = TextGray, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        val formattedDate = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchDate(match.date)
                        val startTime = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchTime(match.startTime)
                        val endTime = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchTime(match.endTime)
                        Text(
                            text = "$formattedDate • $startTime - $endTime", 
                            style = MaterialTheme.typography.bodySmall, 
                            color = TextGray
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PersonOutline, contentDescription = null, tint = TextGray, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${match.playersPerSide} a side @${match.organizer.firstName} ${match.organizer.lastName}", 
                            style = MaterialTheme.typography.bodySmall, 
                            color = TextGray
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    // Status Badge
                    Surface(
                        color = statusColor,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = match.status.capitalize(),
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${match.price} $currency",
                        style = MaterialTheme.typography.titleMedium, 
                        color = WarningYellow
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onViewDetailsClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(stringResource(Res.string.profile_view_details), color = TextDark, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// --- TAB 3: Reviews ---

// Card Type Configuration
sealed class CardType {
    abstract val bgBrush: Brush
    abstract val borderBrush: Brush
    abstract val textColor: Color
    abstract val dividerColor: Color

    object Gold : CardType() {
        override val bgBrush = Brush.verticalGradient(
            listOf(Color(0xFFF9E7A3), Color(0xFFC5A34B))
        )
        override val borderBrush = Brush.linearGradient(
            listOf(Color(0xFFFFE082), Color(0xFFD4AF37))
        )
        override val textColor = Color(0xFF3B3416)
        override val dividerColor = Color(0xFF3B3416).copy(alpha = 0.3f)
    }
}

// Player Stats Data Class
data class PlayerStats(
    val pac: Int = 88,
    val sho: Int = 85,
    val pas: Int = 90,
    val dri: Int = 92,
    val def: Int = 45,
    val phy: Int = 75
)

@Composable
fun StatLine(label: String, value: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.width(30.dp)
        )
        Text(
            text = value.toString(),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
    }
}

// THE EXACT FIFA CARD SHAPE
val ExactFifaCardShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height

    // Start at top center
    moveTo(w * 0.5f, 0f)

    // Top Right shoulder
    cubicTo(w * 0.75f, 0f, w * 0.85f, h * 0.02f, w * 0.88f, h * 0.06f)
    
    // Top Right Notch
    quadraticBezierTo(w * 0.92f, h * 0.08f, w, h * 0.14f)
    
    // Right Edge
    lineTo(w, h * 0.82f)
    
    // Bottom Right Curve to point
    quadraticBezierTo(w, h * 0.92f, w * 0.5f, h)
    
    // Bottom Left Curve from point
    quadraticBezierTo(0f, h * 0.92f, 0f, h * 0.82f)
    
    // Left Edge
    lineTo(0f, h * 0.14f)
    
    // Top Left Notch
    quadraticBezierTo(w * 0.08f, h * 0.08f, w * 0.12f, h * 0.06f)
    
    // Top Left shoulder back to start
    cubicTo(w * 0.15f, h * 0.02f, w * 0.25f, 0f, w * 0.5f, 0f)
    
    close()
}

@Composable
fun FifaUltimateCard(
    rating: String = "88",
    position: String = "ST",
    name: String = "MOHAMMAD ALAA",
    bio: String = "Passionate midfielder with 5+ years of experience. Always ready for the next challenge on the field.",
    cardType: CardType = CardType.Gold,
    stats: PlayerStats = PlayerStats(),
    profileImage: String? = null,
    location: String? = null,
    selfRanking: String = "8.8",
    matches: String = "45",
    nationality: String? = null
) {
    val shape = ExactFifaCardShape

    Box(
        modifier = Modifier
            .width(280.dp)
            .height(420.dp)
            .border(3.dp, cardType.borderBrush, shape)
            .border(1.dp, Color.Black.copy(alpha = 0.3f), shape)
            .clip(shape)
            .background(cardType.bgBrush)
    ) {
        // A. Texture Background (Diagonal Lines)
        Box(
            modifier = Modifier.fillMaxSize().drawBehind {
                val step = 20f
                for (x in 0 until size.width.toInt() step step.toInt()) {
                    drawLine(
                        color = Color.Black.copy(alpha = 0.05f),
                        start = Offset(x.toFloat(), 0f),
                        end = Offset(x.toFloat() - size.height, size.height),
                        strokeWidth = 2f
                    )
                }
            }
        )

        // B. Player Image (Background Layer)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .fillMaxHeight(0.65f)
                .align(Alignment.TopCenter)
                .padding(top = 30.dp)
        ) {
            Image(
                painter = painterResource( Res.drawable.profileofplayer),
                contentDescription = "Player",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        // C. Top Left Info (Rating/Position)
        Column(
            modifier = Modifier.padding(top = 40.dp, start = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = rating,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                color = cardType.textColor
            )
            Text(
                text = position,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = cardType.textColor
            )
            HorizontalDivider(
                color = cardType.dividerColor,
                thickness = 1.dp,
                modifier = Modifier.width(20.dp).padding(vertical = 4.dp)
            )
        }

        // D. Bottom Info (Name & Stats)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 50.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Player Name
            Text(
                text = name.uppercase(),
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = cardType.textColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = Shadow(
                        color = Color.White.copy(0.3f),
                        offset = Offset(1f, 1f),
                        blurRadius = 2f
                    )
                )
            )

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(
                color = cardType.dividerColor,
                thickness = 1.dp,
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(0.85f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    StatLine("PAC", stats.pac, cardType.textColor)
                    StatLine("SHO", stats.sho, cardType.textColor)
                    StatLine("PAS", stats.pas, cardType.textColor)
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(45.dp)
                        .background(cardType.dividerColor.copy(alpha = 0.3f))
                )
                Column {
                    StatLine("DRI", stats.dri, cardType.textColor)
                    StatLine("DEF", stats.def, cardType.textColor)
                    StatLine("PHY", stats.phy, cardType.textColor)
                }
            }
        }
    }
}

// Color used for the text on the gold card
val FifaCardText = Color(0xFF332D1B)

@Composable
fun RealFifaCard(
    name: String = "MOHAMED ALAA",
    profileImage: String? = null,
    rating: String = "88",
    position: String = "",
    selfRanking: String = "7",
    matches: String = "100",
    location: String? = "Berlin, Germany",
    nationality: String? = null
) {
    val font = ChivoFontFamily

    val locParts = location?.split(",")?.map { it.trim() } ?: listOf("BERLIN", "GERMANY")
    val displayCountry = if (!nationality.isNullOrEmpty()) {
        nationality.uppercase()
    } else {
        (locParts.getOrNull(1) ?: "GERMANY").uppercase()
    }

    // Fixed card dimensions — portrait aspect ratio
    val cardWidth = 290.dp
    val cardHeight = 400.dp

    Box(
        modifier = Modifier
            .width(cardWidth)
            .height(cardHeight)
    ) {
        // Background card PNG fills entirely
        Image(
            painter = painterResource(Res.drawable.real_fifa_card),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // Top section: left stats + right player image — occupies top 62% of card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = 24.dp,
                    start = 12.dp,
                    end = 12.dp
                )
                .height(cardHeight * 0.55f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT: Rating / Position / Flag
            Column(
                modifier = Modifier.width(100.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Rating number big
                Text(
                    text = (rating.toFloatOrNull()?.toInt() ?: 0).toString(),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    color = FifaCardText,
                    fontFamily = font,
                    lineHeight = 44.sp
                )
                // AVG label
                Text(
                    text = "AVG",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FifaCardText.copy(alpha = 0.8f),
                    fontFamily = font,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                // Position
                Text(
                    text = position,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = FifaCardText,
                    fontFamily = font,
                    maxLines = 1,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Flag badge
                if (!nationality.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(26.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .border(1.dp, FifaCardText.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                    ) {
                        SvgImage(
                            url = "https://flagcdn.com/${nationality.lowercase()}.svg",
                            contentDescription = "Flag",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // RIGHT: Player photo with metallic border
            Box(
                modifier = Modifier
                    .size(145.dp)
                    .clip(CircleShape)
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFF6E29E),
                                Color(0xFFD4AF37),
                                Color(0xFF996515)
                            )
                        ),
                        shape = CircleShape
                    )
            ) {
                Image(
                    painter = rememberAsyncImagePainter(
                        model = profileImage ?: Res.drawable.profileofplayer
                    ),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        }

        // Bottom panel: name + stats — pushed up into the card's lower gold panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(
                    bottom = (cardHeight * 0.165f),
                    start = 12.dp,
                    end = 12.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top divider
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(0.72f),
                thickness = 1.2.dp,
                color = FifaCardText.copy(alpha = 0.3f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Player name
            Text(
                text = name.uppercase(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = FifaCardText,
                fontFamily = font,
                letterSpacing = 1.5.sp,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Bottom divider
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(0.72f),
                thickness = 1.2.dp,
                color = FifaCardText.copy(alpha = 0.3f)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Stats row: Ranking | Matches | Country
            Row(
                modifier = Modifier.fillMaxWidth(0.88f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Self Ranking
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = selfRanking,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = FifaCardText,
                        fontFamily = font
                    )
                    Text(
                        text = "RANK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = FifaCardText.copy(alpha = 0.7f),
                        fontFamily = font,
                        letterSpacing = 1.sp
                    )
                }

                // Divider
                Box(modifier = Modifier.width(1.dp).height(28.dp).background(FifaCardText.copy(alpha = 0.25f)))

                // Matches
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = matches,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = FifaCardText,
                        fontFamily = font
                    )
                    Text(
                        text = "MATCHES",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = FifaCardText.copy(alpha = 0.7f),
                        fontFamily = font,
                        letterSpacing = 1.sp
                    )
                }

                // Divider
                Box(modifier = Modifier.width(1.dp).height(28.dp).background(FifaCardText.copy(alpha = 0.25f)))

                // Country
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = displayCountry,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = FifaCardText,
                        fontFamily = font,
                        maxLines = 1
                    )
                    Text(
                        text = "COUNTRY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = FifaCardText.copy(alpha = 0.7f),
                        fontFamily = font,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
fun FifaCardWithDownload(
    name: String, 
    profileImage: String?, 
    rating: String = "88",
    user: com.moveup.semicolonltd.domain.model.User?
) {
    val graphicsLayer = rememberGraphicsLayer()
    val coroutineScope = rememberCoroutineScope()
    
    // Extract position from user location and map to abbreviation
    val position = user?.location?.let { locationName ->
        val rawPosition = if (locationName.contains(" - ")) {
            locationName.substringAfter(" - ").trim()
        } else {
            locationName.split(" ").firstOrNull() ?: "ST"
        }
        
        when (rawPosition.lowercase()) {
            "defender" -> "DEF"
            "midfielder" -> "MID"
            "attacker", "forward", "striker" -> "ATT"
            "goalkeeper" -> "GK"
            else -> if (rawPosition.length > 3) rawPosition.take(3).uppercase() else rawPosition.uppercase()
        }
    } ?: "ST"
    
    val selfRanking = user?.selfRanking ?: "7"
    val matches = user?.gamesPlayed?.toString() ?: "100"
    val location = user?.location ?: "Berlin, Germany"
    val nationality = user?.nationality

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Error and Download Icon Row (Above FIFA Card)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Side: Red Error Icon
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .border(
                        width = 1.5.dp,
                        color = Color(0xFFFF4D4D), // Red color
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PriorityHigh, // Exclamation mark
                    contentDescription = "Error",
                    tint = Color(0xFFFF4D4D),
                    modifier = Modifier.size(14.dp)
                )
            }

                        val msgSaved = stringResource(Res.string.profile_card_saved)
            val msgFailed = stringResource(Res.string.profile_card_failed)
            val msgErrorFormat = stringResource(Res.string.profile_card_error)
            
            // Right Side: Download Icon
            IconButton(
                onClick = {
                    com.moveup.semicolonltd.util.saveCardToGallery(
                        graphicsLayer = graphicsLayer,
                        coroutineScope = coroutineScope,
                        fileName = "FIFA_Card_${kotlinx.datetime.Clock.System.now().toEpochMilliseconds()}.png",
                        msgSaved = msgSaved,
                        msgFailed = msgFailed,
                        msgErrorFormat = msgErrorFormat
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Default.FileDownload, // Download icon
                    contentDescription = "Download",
                    tint = Color.Gray
                )
            }
        }
        
        // The FIFA Card with graphics layer for screenshot
        Box(
            modifier = Modifier.drawWithContent {
                graphicsLayer.record {
                    this@drawWithContent.drawContent()
                }
                drawLayer(graphicsLayer)
            }
        ) {
            // Add horizontal padding inside the screenshot area
            Box(
                modifier = Modifier.padding(horizontal = 40.dp, vertical = 0.dp),
                contentAlignment = Alignment.Center
            ) {
                RealFifaCard(
                    name = name, 
                    profileImage = profileImage, 
                    rating = rating,
                    position = position,
                    selfRanking = selfRanking,
                    matches = matches,
                    location = location,
                    nationality = nationality
                )
            }
        }
    }
}



fun LazyListScope.ReviewsSection(
    name: String, 
    profileImage: String?, 
    rating: String = "88",
    user: com.moveup.semicolonltd.domain.model.User?,
    reviews: List<com.moveup.semicolonltd.domain.model.Review> = emptyList(),
    onUserClick: (Int, String, String?) -> Unit
) {
    // FIFA Ultimate Team Card with Download Button
    item {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            FifaCardWithDownload(name, profileImage, rating, user)
        }
    }
    
    // Review items
    if (reviews.isEmpty()) {
        item {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(Res.string.profile_no_reviews), color = TextGray)
            }
        }
    } else {
        items(reviews) { review ->
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                ReviewItem(review, onUserClick)
            }
        }
    }
}

@Composable
fun ReviewItem(
    review: com.moveup.semicolonltd.domain.model.Review,
    onUserClick: (Int, String, String?) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // User Info Clickable Area
                Row(
                    modifier = Modifier
                        .clickable { 
                            onUserClick(
                                review.user.id,
                                review.user.name,
                                review.user.image
                            ) 
                        }
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reviewer Avatar
                    val painter = rememberAsyncImagePainter(
                        model = review.user.image ?: Res.drawable.profileofplayer,
                        placeholder = painterResource(Res.drawable.profileofplayer),
                        error = painterResource(Res.drawable.profileofplayer)
                    )
                    Image(
                        painter = painter,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.LightGray)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(review.user.name, style = MaterialTheme.typography.titleSmall, color = TextDark)
                        Text(
                            text = review.user.role.capitalize(), 
                            color = SuccessGreen, 
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                // Stars
                Row {
                    val rating = review.rating ?: 0
                    repeat(5) { index ->
                        val tint = if (index < rating) WarningYellow else Color.LightGray
                        Icon(Icons.Default.Star, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = review.comment ?: stringResource(Res.string.profile_no_comment),
                style = MaterialTheme.typography.bodyMedium,
                color = TextGray,
                lineHeight = 20.sp
            )
        }
    }
}

private fun String.capitalize(): String {
    return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}






