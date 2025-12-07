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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveup.R
import com.example.moveup.presentation.home.LocalNavAnimatedVisibilityScope
import com.example.moveup.presentation.home.LocalSharedTransitionScope

// --- Custom Colors ---
val BrandBlue = Color(0xFF007AFF)
val TextDark = Color(0xFF111111)
val TextGray = Color(0xFF757575)
val SuccessGreen = Color(0xFF4CAF50) // For "Played" or "Approved"
val WarningYellow = Color(0xFFFFC107) // For Stars/Badges
val DangerRed = Color(0xFFFF5252)     // For "Cancelled"
val LightBlueBg = Color(0xFFE3F2FD)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun PlayerProfileScreen(
    onBackClick: () -> Unit = {}
) {
    // State for Main Tabs
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Profile", "Activity", "Reviews")
    
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Top Bar
            TopBar(onBackClick = onBackClick)
            
            // Scrollable Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Header Section
                ProfileHeader()
                
                // Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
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
                
                // Tab Content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFAFAFA))
                ) {
                    when (selectedTab) {
                        0 -> ProfileOverviewTab()
                        1 -> ActivityTab()
                        2 -> ReviewsTab()
                    }
                }
            }
        }
    }
}

@Composable
fun TopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = TextDark
            )
        }
        Text(
            text = "Player's Profile",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProfileHeader() {
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalNavAnimatedVisibilityScope.current
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Image
        if (sharedTransitionScope != null && animatedVisibilityScope != null) {
            with(sharedTransitionScope) {
                Image(
                    painter = painterResource(id = R.drawable.profileofplayer),
                    contentDescription = "Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .sharedElement(
                            rememberSharedContentState(key = "profile_image"),
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                        .border(3.dp, Color.White, CircleShape)
                )
            }
        } else {
            Image(
                painter = painterResource(id = R.drawable.profileofplayer),
                contentDescription = "Profile",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .border(3.dp, Color.White, CircleShape)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Mohammad Alaa",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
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

@Composable
fun StatsCard() {
    // Define colors from your design
    val cardBg = Color.White
    val statLabel = TextGray
    val statValue = TextDark

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "Overall Performance",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatItem(label = "Matches", value = "42", color = BrandBlue)
                StatItem(label = "Goals", value = "18", color = SuccessGreen)
                StatItem(label = "Assists", value = "12", color = WarningYellow)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- Progress Section ---
            Text(
                "Player Rating",
                style = MaterialTheme.typography.labelMedium,
                color = statLabel
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Overall rating label
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Overall", style = MaterialTheme.typography.bodyMedium, color = statValue)
                Text("4.5/5", fontWeight = FontWeight.Bold, color = SuccessGreen)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { 0.9f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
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

@Composable
fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 12.sp, color = TextGray)
    }
}
