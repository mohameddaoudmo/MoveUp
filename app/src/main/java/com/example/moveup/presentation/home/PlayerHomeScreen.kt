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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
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
    onNavigateToProfile: () -> Unit = {},
    onNavigateToPickSport: () -> Unit = {}
) {
    Scaffold(
        containerColor = BackgroundWhite,
        bottomBar = { 
            com.example.moveup.presentation.common.HomeBottomNavigation(
                currentRoute = "home",
                onProfileClick = onNavigateToProfile,
                onSportsClick = onNavigateToPickSport
            ) 
        }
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
@OptIn(ExperimentalSharedTransitionApi::class)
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
                    )                        .size(50.dp)

                        .clip(CircleShape)

                ) {
                Image(
                    painter = painterResource(id = R.drawable.profileofplayer),
                    contentDescription = "Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier

                        .clickable { onProfileClick() }
                )
            }}
        } else {
            Image(
                painter = painterResource(id = R.drawable.profileofplayer),
                contentDescription = "Profile",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .clickable { onProfileClick() }
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))

        // Greeting
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Hello , Mohamed !",
                style = MaterialTheme.typography.titleMedium,
                color = TextBlack
            )
            Text(
                text = "Ready to join a match today?",
                style = MaterialTheme.typography.bodySmall,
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
            val bgColor = if (isSelected) PrimaryBlue else Color(0xffE9F4FF)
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
                    style = MaterialTheme.typography.labelMedium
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
            style = MaterialTheme.typography.titleLarge,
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
                    .padding(start = 15.dp, top = 22.dp)
                    .fillMaxWidth(0.6f)
            ) {
                Spacer(modifier = Modifier.height(30.dp))
                Text(
                    "Ready To Play",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "#MOVEUP_SQUAD",
                    color = PrimaryBlue,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        "View Details ↗",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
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
                painter = painterResource(id = R.drawable.selectiontwofourx),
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
                        style = MaterialTheme.typography.labelMedium,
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
                    Text(title, style = MaterialTheme.typography.titleMedium, color = Color.Black)
                    Text(price, style = MaterialTheme.typography.titleMedium, color = CardYellow)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.size(14.dp), tint = TextGray)
                    Text(
                        hostName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGray,
                        modifier = Modifier.padding(start=4.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(14.dp), tint = TextGray)
                    Text(
                        distance,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGray,
                        modifier = Modifier.padding(start=4.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Icon(Icons.Default.Groups, null, modifier = Modifier.size(14.dp), tint = TextGray)
                    Text(
                        players,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGray,
                        modifier = Modifier.padding(start=4.dp)
                    )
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
                    Text(
                        color = Color.White,
                        text = "Claim Spot",
                        style = MaterialTheme.typography.labelLarge
                    )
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
            Text("Riverside Sports", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text("Ground", color = Color.White, style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = Color.White, modifier = Modifier.size(12.dp))
                Text(" 0.8 Km", color = Color.White, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(color = CardYellow, shape = RoundedCornerShape(12.dp)) {
                Text(
                    "Grass",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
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
                Text(" 6.1", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

// --- HELPERS ---

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = TextBlack,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
    )
}

@Composable
fun DateRibbon(modifier: Modifier = Modifier) {
    Box (

        modifier = modifier.size(70.dp).padding(start = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            RibbonIcon()
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text("10 JUN", style = MaterialTheme.typography.labelMedium, color = Color.Black)
            Spacer(modifier.height(5.dp))
            Text("6:30PM", style = MaterialTheme.typography.labelSmall,color = Color.Black)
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
            label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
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
            label = { Text("Search", style = MaterialTheme.typography.labelSmall) },
            selected = false,
            onClick = {},
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.SportsSoccer, contentDescription = null) },
            label = { Text("Sports", style = MaterialTheme.typography.labelSmall) },
            selected = false,
            onClick = {},
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
            label = { Text("Wallet", style = MaterialTheme.typography.labelSmall) },
            selected = false,
            onClick = {},
            colors = NavigationBarItemDefaults.colors(
                unselectedIconColor = TextGray,
                unselectedTextColor = TextGray
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.PersonOutline, contentDescription = null) },
            label = { Text("Profile", style = MaterialTheme.typography.labelSmall) },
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


// 1. Create the Custom Shape Class
class RibbonShape(private val cutoutHeightRatio: Float = 0.25f) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            // 1. Start at Top-Left
            moveTo(0f, 0f)

            // 2. Draw line to Top-Right
            lineTo(size.width, 0f)

            // 3. Draw line to Bottom-Right
            lineTo(size.width, size.height)

            // 4. Draw line to the Bottom-Center "Notch" (The key part)
            // We go up from the bottom by the cutoutHeight
            val cutoutHeight = size.height * cutoutHeightRatio
            lineTo(size.width / 2f, size.height - cutoutHeight)

            // 5. Draw line to Bottom-Left
            lineTo(0f, size.height)

            // 6. Close the path back to Top-Left
            close()
        }
        return Outline.Generic(path)
    }
}

// 2. How to use it
@Composable
fun RibbonIcon() {
    // The specific yellow color from your image
    val RibbonYellow = Color(0xFFF8D07E)

    Box(
        modifier = Modifier
            .size(width = 60.dp, height = 80.dp) // Adjust size as needed
            .clip(RibbonShape(cutoutHeightRatio = 0.2f)) // Apply the shape
            .background(RibbonYellow) // Apply the color
    )
}

@Preview
@Composable
fun PreviewRibbon() {
    Box(
        modifier = Modifier
            .size(200.dp)
            .background(Color.White),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        RibbonIcon()
    }
}