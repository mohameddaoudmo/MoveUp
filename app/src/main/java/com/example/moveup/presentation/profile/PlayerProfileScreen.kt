package com.example.moveup.presentation.profile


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
    onBackClick: () -> Unit = {}
) {
    // Scroll State
    val listState = rememberLazyListState()
    
    // Show TopBar Profile when header is scrolled completely out of view
    val showTopBarProfile by remember {
        derivedStateOf {
            // The header is the first item (index 0). 
            // We want to show the top bar profile ONLY when the header is no longer the first visible item.
            listState.firstVisibleItemIndex > 0
        }
    }

    // State for Main Tabs
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Profile", "Activity", "Reviews")

    // State for Activity Tab (Hoisted)
    var activitySelectedOption by remember { mutableStateOf("Upcoming") }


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
                            contentDescription = "Back",
                            tint = TextDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Player's Profile",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    
                    Spacer(modifier = Modifier.weight(1f))

                    AnimatedVisibility(
                        visible = showTopBarProfile,
                        enter = fadeIn() + expandHorizontally(),
                        exit = fadeOut() + shrinkHorizontally()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.profileofplayer),
                            contentDescription = "Profile Small",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .border(1.dp, Color.LightGray, CircleShape)
                        )
                    }
                }
            }
        },
        containerColor = Color.White,
        contentColor = Color.Black
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
            // Background Decoration Image - Behind everything
            Image(
                painter = painterResource(id = R.drawable.shape), // Change to your decoration image
                contentDescription = "Background Decoration",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                alpha = 0.15f // Make it subtle
            )

            // Content on top of background
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .padding(top = padding.calculateTopPadding())
                    .fillMaxSize()
            ) {
                // 1. Header Section (Avatar, Bio, Wave Background)
                item {
                    ProfileHeader()
                }

                // 2. Tab Row (Sticky Header)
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

                // 3. Tab Content
                // We use a background wrapper for the content area look if needed, 
                // but since items are direct children of LazyColumn, we can't easily wrap them all in a background Box 
                // unless we render them inside one 'item' which defeats the recycling purpose for lists.
                // However, given the design, the background applied to the parent Box (lines 101/150 in original) 
                // might be desired. The original used `Color(0xFFFAFAFA).copy(alpha = 0.95f)`.
                // We will apply this background to the items themselves or just accept the main background.
                // For simplicity and performance, we'll let them sit on the main white background or add a background modifier to the items.
                
                when (selectedTab) {
                    0 -> ProfileOverviewSection()
                    1 -> ActivitySection(
                        selectedOption = activitySelectedOption,
                        onOptionSelected = { activitySelectedOption = it }
                    )
                    2 -> ReviewsSection()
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
fun ProfileHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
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
                                painter = painterResource(id = R.drawable.profileofplayer),
                                contentDescription = "Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier

                            )
                        }}
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.profileofplayer),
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
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Mohammad Alaa",
                style = MaterialTheme.typography.headlineSmall,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Passionate midfielder with 5+ years of experience. Always ready for the next challenge on the field.",
                textAlign = TextAlign.Center,
                color = TextGray,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}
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
                        Text("100", style = MaterialTheme.typography.headlineMedium, color = animatedColor)
                        Text(" %", style = MaterialTheme.typography.titleMedium, color = animatedColor, modifier = Modifier.padding(bottom = 3.dp))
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
                Text("Excellent", style = MaterialTheme.typography.labelMedium, color = animatedColor)
                Text("100%", style = MaterialTheme.typography.labelSmall, color = TextGray)
            }
        }
    }
}
// --- TAB 1: Profile Overview ---

fun LazyListScope.ProfileOverviewSection() {
    item {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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

fun LazyListScope.ActivitySection(
    selectedOption: String,
    onOptionSelected: (String) -> Unit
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
            TabButton(text = "Upcoming Matches", isSelected = selectedOption == "Upcoming", modifier = Modifier.weight(1f)) {
                onOptionSelected("Upcoming")
            }
            TabButton(text = "Played Matches", isSelected = selectedOption == "Played", modifier = Modifier.weight(1f)) {
                onOptionSelected("Played")
            }
        }
    }

    // Match Items
    if (selectedOption == "Upcoming") {
        item { 
           Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
               MatchCard(status = "Approved", price = "$12", color = SuccessGreen) 
           }
        }
        item { 
           Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
               MatchCard(status = "Cancelled", price = "$9", color = DangerRed) 
           }
        }
    } else {
        items(3) {
           Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                MatchCard(status = "Played", price = "$12", color = SuccessGreen)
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

fun LazyListScope.ReviewsSection() {
    items(20) {
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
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
