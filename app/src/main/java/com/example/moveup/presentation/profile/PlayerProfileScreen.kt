package com.example.moveup.presentation.profile


import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.drawToBitmap
import java.io.File
import java.io.FileOutputStream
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
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveup.R

import coil.compose.rememberAsyncImagePainter
import coil.compose.AsyncImage
import com.example.moveup.presentation.common.LocalNavAnimatedVisibilityScope
import com.example.moveup.presentation.common.LocalSharedTransitionScope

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
                    ProfileHeader(name, profileImage)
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
                    2 -> ReviewsSection(name, profileImage)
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
fun ProfileHeader(name: String, profileImage: String?) {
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
                                painter = rememberAsyncImagePainter(model = profileImage ?: R.drawable.profileofplayer),
                                contentDescription = "Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                            )
                        }}
                } else {
                     if (profileImage != null) {
                        coil.compose.AsyncImage(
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
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = name,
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
    stats: PlayerStats = PlayerStats()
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
                painter = painterResource(id = R.drawable.profileofplayer),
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

@Composable
fun RareGoldCardFixed(
    playerName: String = "MOHAMED ALAA",
    profileImage: String? = null,
    overall: String = "88",
    position: String = "ST",
    ranking: String = "7 SELF RANKING",
    matches: String = "MATCHES : 100",
    city: String = "BERLIN",
    country: String = "GERMANY",
) {
    val oliveColor = Color(0xFF3D3B10)

    Box(
        modifier = Modifier
            .width(200.dp)
            .height(220.dp)
            .background(Color.Transparent)
    ) {

        Image(
            painter = painterResource(id = R.drawable.cardfifa),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.3f
                    scaleY = 1.3f
                },
            contentScale = ContentScale.Crop
        )
Column {
    // 3. TOP LEFT INFO (Rating, Pos, Flag)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        Column(
            modifier = Modifier.padding(start = 5.dp),
            horizontalAlignment = Alignment.Start
        )
        {

            Text(
                text = overall,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = oliveColor
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = position,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = oliveColor
            )
            Spacer(modifier = Modifier.height(10.dp))
            Image(
                painter = painterResource(id = R.drawable.moveup),
                contentDescription = null,
                modifier = Modifier.width(40.dp).height(25.dp),
                contentScale = ContentScale.FillBounds
            )

        }
        // 2. PLAYER IMAGE (Moved slightly left to not go off the right edge)
            Image(
                painter = rememberAsyncImagePainter(model = profileImage ?: R.drawable.profileofplayer),
                contentDescription = null,
                modifier = Modifier.size(100.dp).clip(CircleShape)
                    .padding(top = 5.dp, end = 5.dp),
                contentScale = ContentScale.Fit
            )
    }
    // 4. THE PLAYER NAME (Locked to the horizontal bar)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = playerName.uppercase(),
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = oliveColor,
            textAlign = TextAlign.Center,
            modifier = Modifier
        )
    }
}

        // 5. FOOTER SECTION (Ranking, Matches, City, Country)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Row 1: Ranking & Matches
            Row(
                modifier = Modifier.fillMaxWidth(0.8f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(text = ranking, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = oliveColor)
                Text(text = matches, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = oliveColor)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Row 2: City & Country
            Row(
                modifier = Modifier.fillMaxWidth(0.7f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(text = city, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = oliveColor)
                Text(text = country, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = oliveColor)
            }
        }
    }
}

@Composable
fun FifaCardWithDownload(name: String, profileImage: String?) {
    val context = LocalContext.current
    val graphicsLayer = rememberGraphicsLayer()
    val coroutineScope = rememberCoroutineScope()
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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
                modifier = Modifier.padding(horizontal = 40.dp, vertical = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                RareGoldCardFixed(playerName = name, profileImage = profileImage)
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Download Button
        Button(
            onClick = {
                coroutineScope.launch {
                    val bitmap = graphicsLayer.toImageBitmap().asAndroidBitmap()
                    saveBitmapToGallery(context, bitmap, "FIFA_Card_${System.currentTimeMillis()}.png")
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Download Card",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Download Card",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// Helper function to save bitmap to gallery
private fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String) {
    try {
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MoveUp")
        }
        
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        uri?.let {
            context.contentResolver.openOutputStream(it)?.use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            }
            android.widget.Toast.makeText(context, "Card saved to Gallery!", android.widget.Toast.LENGTH_LONG).show()
        } ?: run {
            android.widget.Toast.makeText(context, "Failed to save card", android.widget.Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "Error: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        e.printStackTrace()
    }
}

fun LazyListScope.ReviewsSection(name: String, profileImage: String?) {
    // FIFA Ultimate Team Card with Download Button
    item {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            FifaCardWithDownload(name, profileImage)
        }
    }
    
    // Review items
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
