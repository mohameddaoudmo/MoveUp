package com.example.moveup.presentation.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveup.R
import com.example.moveup.presentation.home.LocalNavAnimatedVisibilityScope
import com.example.moveup.presentation.home.LocalSharedTransitionScope

import androidx.constraintlayout.compose.ExperimentalMotionApi
import androidx.constraintlayout.compose.MotionLayout
import androidx.constraintlayout.compose.MotionScene
import androidx.constraintlayout.compose.layoutId
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp

// --- Custom Colors ---
val BrandBlue = Color(0xFF007AFF)
val TextDark = Color(0xFF111111)
val TextGray = Color(0xFF757575)
val SuccessGreen = Color(0xFF4CAF50) // For "Played" or "Approved"
val WarningYellow = Color(0xFFFFC107) // For Stars/Badges
val DangerRed = Color(0xFFFF5252)     // For "Cancelled"
val LightBlueBg = Color(0xFFE3F2FD)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMotionApi::class)
@Composable
fun PlayerProfileScreen(
    onBackClick: () -> Unit = {}
) {
    // State for Main Tabs
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Profile", "Activity", "Reviews")

    val context = LocalContext.current
    val motionScene = remember {
        context.resources.openRawResource(R.raw.profile_motion_scene).readBytes().decodeToString()
    }

    // Scroll state for MotionLayout
    val scrollState = rememberScrollState()
    
    // Target progress for snapping behavior
    var targetProgress by remember { mutableFloatStateOf(0f) }
    
    // Animated progress with buttery smooth spring animation
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "header_collapse_animation"
    )
    
    // Calculate progress based on scroll - smaller value for quicker response
    val maxHeaderScroll = with(LocalDensity.current) { 80.dp.toPx() }
    
    // Track scroll progress and implement intelligent snap behavior
    LaunchedEffect(scrollState.value) {
        val rawProgress = (scrollState.value / maxHeaderScroll).coerceIn(0f, 1f)
        
        // Snap with lower threshold for quicker collapse
        targetProgress = if (rawProgress > 0.3f) 1f else 0f
    }

    Scaffold(
        containerColor = Color.White
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            MotionLayout(
                motionScene = MotionScene(content = motionScene),
                progress = animatedProgress,
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. Background Image
                Image(
                    painter = painterResource(id = R.drawable.shape),
                    contentDescription = "Background Decoration",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .layoutId("background_image")
                        .alpha(0.15f)
                )

                // 6. Name (Header)
                Text(
                    text = "Mohammad Alaa",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextDark,
                    modifier = Modifier.layoutId("user_name")
                )

                // 7. Bio (Header)
                Text(
                    text = "Passionate midfielder with 5+ years of experience. Always ready for the next challenge on the field.",
                    textAlign = TextAlign.Center,
                    color = TextGray,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 20.sp,
                    modifier = Modifier.layoutId("user_bio")
                )

                // 9. Content (Scrollable) - Placed before tabs/topbar to be behind them
                Box(
                    modifier = Modifier
                        .layoutId("content")
                        .verticalScroll(scrollState)
                        .background(Color(0xFFFAFAFA))
                ) {
                    Column {
                         when (selectedTab) {
                            0 -> ProfileOverviewTab()
                            1 -> ActivityTab()
                            2 -> ReviewsTab()
                        }
                        // Bottom padding
                        Spacer(modifier = Modifier.height(50.dp))
                    }
                }

                // 8. Tabs (Sticky) - Placed after content to be on top
                Box(modifier = Modifier.layoutId("tabs")) {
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

                // 2. Top Bar Background (White when collapsed)
                Box(
                    modifier = Modifier
                        .layoutId("top_bar_bg")
                        .background(Color.White)
                )

                // 3. Back Button
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.layoutId("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextDark
                    )
                }

                // 4. Title "Player's Profile"
                Text(
                    text = "Player's Profile",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    modifier = Modifier.layoutId("screen_title")
                )

                // 5. Profile Image (On top of everything in end state)
                ProfileImage(modifier = Modifier.layoutId("profile_image"))
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProfileImage(modifier: Modifier = Modifier) {
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalNavAnimatedVisibilityScope.current
    
    if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Image(
                painter = painterResource(id = R.drawable.profileofplayer),
                contentDescription = "Profile",
                contentScale = ContentScale.Crop,
                modifier = modifier
                    .clip(CircleShape)
                    .sharedElement(
                        rememberSharedContentState(key = "profile_image"),
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                    .border(3.dp, Color.White, CircleShape)
                    .background(Color.LightGray)
            )
        }
    } else {
        Image(
            painter = painterResource(id = R.drawable.profileofplayer),
            contentDescription = "Profile",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .clip(CircleShape)
                .border(3.dp, Color.White, CircleShape)
                .background(Color.LightGray)
        )
    }
}


// --- Header Components ---


@Composable
fun StatsCard() {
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
                            "Games Played",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGray
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("5", style = MaterialTheme.typography.headlineMedium, color = TextDark)
                    Text("This Season", style = MaterialTheme.typography.labelSmall, color = TextGray)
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
                            "Reliability",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGray
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("100", style = MaterialTheme.typography.headlineMedium, color = SuccessGreen)
                        Text(" %", style = MaterialTheme.typography.titleMedium, color = SuccessGreen, modifier = Modifier.padding(bottom = 3.dp))
                    }
                    Text("Perfect Score", style = MaterialTheme.typography.labelSmall, color = TextGray)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Middle Section: Progress Bar with Animation ---
            LinearProgressIndicator(
                progress = { animatedProgress }, // Use animated value
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp) // Thicker bar
                    .clip(RoundedCornerShape(10.dp)), // Rounded ends
                color = SuccessGreen,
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
                Text("Excellent", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
                Text("100%", style = MaterialTheme.typography.labelSmall, color = TextGray)
            }
        }
    }
}
// --- TAB 1: Profile Overview ---

@Composable
fun ProfileOverviewTab() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        StatsCard()
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = {},
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Default.BarChart, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("View Full Stats", color = Color.White, style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("About", style = MaterialTheme.typography.titleLarge, color = TextDark)
        Spacer(modifier = Modifier.height(16.dp))

        // Info Rows
        InfoRow(icon = Icons.Outlined.LocationOn, title = "Location", subtitle = "Egypt")
        InfoRow(icon = Icons.Outlined.Person, title = "Position", subtitle = "Midfielder")
        InfoRow(icon = Icons.Outlined.DateRange, title = "Age", subtitle = "26 Years Old")
        InfoRow(icon = Icons.Default.Star, title = "Playing Style", subtitle = "Attacking, Technical")
    }
}

@Composable
fun InfoRow(icon: ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = TextDark)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, style = MaterialTheme.typography.bodySmall, color = TextGray)
            Text(subtitle, style = MaterialTheme.typography.titleSmall, color = TextDark)
        }
    }
}

// --- TAB 2: Activity ---

@Composable
fun ActivityTab() {
    var selectedOption by remember { mutableStateOf("Upcoming") } // or "Played"

    Column(modifier = Modifier.fillMaxSize()) {
        // Custom Segmented Control
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .background(Color(0xFFF0F0F0), RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            TabButton(text = "Upcoming Matches", isSelected = selectedOption == "Upcoming", modifier = Modifier.weight(1f)) {
                selectedOption = "Upcoming"
            }
            TabButton(text = "Played Matches", isSelected = selectedOption == "Played", modifier = Modifier.weight(1f)) {
                selectedOption = "Played"
            }
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (selectedOption == "Upcoming") {
                MatchCard(status = "Approved", price = "$12", color = SuccessGreen)
                MatchCard(status = "Cancelled", price = "$9", color = DangerRed)
                MatchCard(status = "Approved", price = "$15", color = SuccessGreen)
            } else {
                repeat(5) {
                    MatchCard(status = "Played", price = "$12", color = SuccessGreen)
                }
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
fun MatchCard(status: String, price: String, color: Color) {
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
                Column {
                    Text("Friday Night League", style = MaterialTheme.typography.titleMedium, color = TextDark)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = TextGray, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Apr 5, 2024, 2:00 PM : 3:00 PM", style = MaterialTheme.typography.bodySmall, color = TextGray)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PersonOutline, contentDescription = null, tint = TextGray, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("5 a side @Mohamed alaa", style = MaterialTheme.typography.bodySmall, color = TextGray)
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    // Status Badge
                    Surface(
                        color = color,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = status,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(price, style = MaterialTheme.typography.titleMedium, color = WarningYellow)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("View Details", color = TextDark, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

// --- TAB 3: Reviews ---

@Composable
fun ReviewsTab() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(6) {
            ReviewItem()
        }
    }
}

@Composable
fun ReviewItem() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Reviewer Avatar
                Image(
                    painter = painterResource(id = R.drawable.profileofplayer), // Replace
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.LightGray)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Duha Osama", style = MaterialTheme.typography.titleSmall, color = TextDark)
                    Text("Midfielder", color = SuccessGreen, style = MaterialTheme.typography.bodySmall)
                }
                // Stars
                Row {
                    repeat(5) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = WarningYellow, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Great player! Always focused and plays with high energy. Really adds value to the match.",
                style = MaterialTheme.typography.bodySmall,
                color = TextGray,
                lineHeight = 18.sp
            )
        }
    }
}

@Preview
@Composable
fun PreviewPlayerProfile() {
    PlayerProfileScreen()
}
