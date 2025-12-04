package com.example.moveup.presentation.home

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moveup.R

// CompositionLocal for AnimatedVisibilityScope and SharedTransitionScope
val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

// --- Colors ---
val PrimaryBlue = Color(0xFF007AFF)
val CardYellow = Color(0xFFFFC107)
val TextBlack = Color(0xFF1A1A1A)
val TextGray = Color(0xFF8E8E93)
val BackgroundWhite = Color(0xFFF9F9F9)

@Composable
fun PlayerHomeScreen(
    onNavigateToMatchDetails: (String) -> Unit = {},
    onNavigateToAddMatch: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    Scaffold(
        containerColor = BackgroundWhite,
        bottomBar = { HomeBottomNavigation(onProfileClick = onNavigateToProfile) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Top Header
            TopHeaderSection(
                onAddClick = onNavigateToAddMatch,
                onProfileClick = onNavigateToProfile
            )

            // 2. Filter Chips
            FilterSection()

            // 3. Upcoming Match Banner
            UpcomingMatchSection()

            // 4. Games Nearby Header & List
            SectionHeader(title = "Games Nearby")
            GameCardItem(
                gameId = "1",
                title = "Central Sports Hub",
                hostName = "Mohamed Alaa",
                distance = "0.4 Km",
                players = "7/10",
                price = "$12",
                imageRes = R.drawable.stauduim1,
                onClaimSpot = onNavigateToMatchDetails
            )
            Spacer(modifier = Modifier.height(16.dp))
            GameCardItem(
                gameId = "2",
                title = "Downtown Arena",
                hostName = "Ahmed Ali",
                distance = "1.2 Km",
                players = "5/12",
                price = "$15",
                imageRes = R.drawable.staduim2,
                onClaimSpot = onNavigateToMatchDetails
            )

            // 5. Featured Playgrounds
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(title = "Featured Playgrounds")
            FeaturedPlaygroundsList()
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// --- 1. HEADER SECTION ---
@Composable
fun TopHeaderSection(
    onAddClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Profile Image (Clickable)
        Image(
            painter = painterResource(id = R.drawable.profileofplayer),
            contentDescription = "Profile",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .clickable { onProfileClick() }
        )
        
        Spacer(modifier = Modifier.width(12.dp))

        // Greeting
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Hello , Mohamed !",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )
            Text(
                text = "Ready to join a match today?",
                fontSize = 13.sp,
                color = TextGray
            )
        }

        // Actions
        IconButton(onClick = onAddClick) {
            Icon(
                imageVector = Icons.Default.AddCircleOutline,
                contentDescription = "Add",
                tint = TextBlack,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.Outlined.Notifications,
            contentDescription = "Notifications",
            tint = TextBlack,
            modifier = Modifier.size(28.dp)
        )
    }
}

// --- 2. FILTER CHIPS ---
@Composable
fun FilterSection() {
    val filters = listOf("All", "Public", "Private", "Football", "Tennis")
    var selectedFilter by remember { mutableStateOf("All") }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 24.dp)
    ) {
        items(filters) { filter ->
            val isSelected = filter == selectedFilter
            val bgColor = if (isSelected) PrimaryBlue else Color.White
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
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// --- 3. UPCOMING MATCH BANNER ---
@Composable
fun UpcomingMatchSection() {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = "Upcoming Match",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextBlack,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp) // Increased height for better pop-out

        ) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter) // Align to bottom so head can pop out top

                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CardYellow)
        )
        {
            Column(
                modifier = Modifier
                    .padding(start = 5.dp, top = 16.dp)
                    .fillMaxWidth(0.6f)
            ) {
                Spacer(modifier = Modifier.height(30.dp))
                Text("Ready To Play", color = Color.White, fontSize = 14.sp)
                Text(
                    "#MOVEUP_SQUAD",
                    color = PrimaryBlue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("View Details ↗", fontSize = 10.sp, color = Color.White)
                }
            }


            
            DateRibbon(modifier = Modifier.align(Alignment.TopStart).padding(start = 10.dp))
        }
            val rotation = rememberInfiniteTransition().animateFloat(
                initialValue = 0f,
                targetValue = 15f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
            Image(
                painter = painterResource(id = R.drawable.ilustrateplayer),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = -1f   // Flip horizontally

                        rotationZ = rotation.value
                    }
                    .align(Alignment.BottomEnd)
                    .fillMaxHeight()
                    .padding(bottom = 0.dp)
            )
        }
    }
}

// --- 4. GAMES NEARBY CARD ---
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun GameCardItem(
    gameId: String,
    title: String,
    hostName: String,
    distance: String,
    players: String,
    price: String,
    imageRes: Int,
    onClaimSpot: (String) -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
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
                                painter = painterResource(id = imageRes),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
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
                            painter = painterResource(id = imageRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                
                DateRibbon(modifier = Modifier.align(Alignment.TopStart).padding(start = 5.dp))
                
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                ) {
                    Text(
                        "Public",
                        color = PrimaryBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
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
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(price, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CardYellow)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.size(14.dp), tint = TextGray)
                    Text(hostName, fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(start=4.dp))
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(14.dp), tint = TextGray)
                    Text(distance, fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(start=4.dp))

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(Icons.Default.Groups, null, modifier = Modifier.size(14.dp), tint = TextGray)
                    Text(players, fontSize = 12.sp, color = TextGray, modifier = Modifier.padding(start=4.dp))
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
                    Text(color= Color.White,text="Claim Spot", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- 5. FEATURED PLAYGROUNDS ---
@Composable
fun FeaturedPlaygroundsList() {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(2) {
            PlaygroundCard()
        }
    }
}

@Composable
fun PlaygroundCard() {
    Box(
        modifier = Modifier
            .width(280.dp)
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.stauduim1),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text("Riverside Sports", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Ground", color = Color.White, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = Color.White, modifier = Modifier.size(12.dp))
                Text(" 0.8 Km", color = Color.White, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(color = CardYellow, shape = RoundedCornerShape(12.dp)) {
                Text("Grass", fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.Star, null, tint = CardYellow, modifier = Modifier.size(14.dp))
                Text(" 6.1", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- HELPERS ---

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextBlack,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
    )
}

@Composable
fun DateRibbon(modifier: Modifier = Modifier) {
    Box (

        modifier = modifier.size(90.dp)
    ) {
        Image(painter = painterResource(R.drawable.bookmark), contentDescription = "",)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 0.dp)
        ) {
            Text("10 JUN", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("6:30PM", fontSize = 10.sp)
        }
    }
}

@Composable
fun HomeBottomNavigation(onProfileClick: () -> Unit = {}) {
    NavigationBar(
        containerColor = Color.White,
        contentColor = PrimaryBlue
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") },
            selected = true,
            onClick = {},
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryBlue,
                selectedTextColor = PrimaryBlue,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text("Search") },
            selected = false,
            onClick = {},
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.SportsSoccer, contentDescription = null) },
            label = { Text("Sports") },
            selected = false,
            onClick = {},
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
            label = { Text("Wallet") },
            selected = false,
            onClick = {},
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.PersonOutline, contentDescription = null) },
            label = { Text("Profile") },
            selected = false,
            onClick = onProfileClick,
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
    }
}

@Preview
@Composable
fun PlayerHomePreview() {
    PlayerHomeScreen()
}
