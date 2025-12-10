package com.example.moveup.presentation.match_details

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveup.R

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
    onBackClick: () -> Unit = {},
    onJoinMatchClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToSignUp: () -> Unit = {}
) {
    var showLoginDialog by remember { mutableStateOf(false) }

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
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
        ) {
            // 1. Image Pager & Thumbnails
            ImageGallerySection(gameId = gameId)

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
                            text = "Friday Night League",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                        Text(
                            text = "Barnard Park Football Pitch",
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
                OrganizerRow()

                Spacer(modifier = Modifier.height(16.dp))

                // Date Time Card
                DateTimeCard()

                Spacer(modifier = Modifier.height(16.dp))

                // Attendees
                AttendeesRow()

                Spacer(modifier = Modifier.height(24.dp))

                // About Section (Expandable)
                ExpandableAboutSection()

                Spacer(modifier = Modifier.height(24.dp))

                // Info List (Location, type, etc)
                InfoItem(
                    icon = Icons.Default.LocationOn,
                    iconBg = LightBlueBg,
                    title = "Barnard Park Football Pitch",
                    subtitle = "36 Guild Street London, UK",
                    hasArrow = true
                )
                InfoItem(
                    icon = Icons.Default.SportsSoccer,
                    iconBg = LightBlueBg,
                    title = "5-a-Side",
                    subtitle = "Friday Night 5-a-Side Championship"
                )
                InfoItem(
                    icon = Icons.Default.Person,
                    iconBg = LightBlueBg,
                    title = "Gender",
                    subtitle = "Co-ed"
                )
                InfoItem(
                    icon = Icons.Default.AttachMoney,
                    iconBg = LightBlueBg,
                    title = "Price",
                    subtitle = "$ 6 Per Player"
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Refund Policy
                RefundPolicyCard()
                
                // Extra space for scrolling above bottom bar
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

// --- Sub-Components ---

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ImageGallerySection(gameId: String) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    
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
                // Placeholder Image
                val sharedTransitionScope = com.example.moveup.presentation.home.LocalSharedTransitionScope.current
                val animatedVisibilityScope = com.example.moveup.presentation.home.LocalNavAnimatedVisibilityScope.current
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                   // Replace with Image(painter = painterResource(id = ...))
                   // For now, using an icon for visualization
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
                                Image(
                                    painter = painterResource(R.drawable.stauduim1), 
                                    contentScale = ContentScale.Crop, 
                                    contentDescription = "",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Image(
                                painter = painterResource(R.drawable.stauduim1), 
                                contentScale = ContentScale.Crop, 
                                contentDescription = "",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
//                    Icon(
//                        Icons.Default.Stadium,
//                        contentDescription = null,
//                        tint = Color.White.copy(alpha = 0.5f),
//                        modifier = Modifier.align(Alignment.Center).size(64.dp)
//                    )
                }
            }
            
            // Pager Indicators
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(3) { iteration ->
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

        // Thumbnails Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(5) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.LightGray)
                )
            }
        }
    }
}

@Composable
fun OrganizerRow() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // Avatar
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(LightBlueBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue)
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column {
            Text("Mohamed Alaa", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Match Organizer", color = TextGray, fontSize = 14.sp)
        }
    }
}

@Composable
fun DateTimeCard() {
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
                    Text("10", fontWeight = FontWeight.Bold, color = TextDark)
                    Text("Mar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("Sunday", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("08:00 PM - 9:00 PM", color = TextGray, fontSize = 14.sp)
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
fun AttendeesRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Overlapping Avatars (Simplified)
        Box(modifier = Modifier.width(100.dp)) {
            repeat(4) { i ->
                Box(
                    modifier = Modifier
                        .padding(start = (i * 20).dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                        .background(Color.Gray)
                )
            }
        }

        Text(
            text = "+12 Attending",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 8.dp)
        )
        Text(
            text = " - 1 Left",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = PrimaryBlue
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = TextGray)
    }
}

@Composable
fun ExpandableAboutSection() {
    var expanded by remember { mutableStateOf(false) }
    val text = "Join us for an exciting Friday night 5-a-side football tournament! This is a competitive yet friendly environment where players of intermediate skill level can showcase their abilities and enjoy the beautiful game."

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
