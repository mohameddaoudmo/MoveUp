package com.moveup.semicolonltd.presentation.playground_dashboard

import androidx.compose.foundation.BorderStroke
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import org.jetbrains.compose.resources.stringResource

import com.moveup.semicolonltd.presentation.common.PremiumBottomNavigation

// --- Colors ---
val PrimaryBlue = Color(0xFF007AFF) // The main brand blue
val BackgroundGray = Color(0xFFF8F9FA) // Light background color
val SurfaceWhite = Color(0xFFFFFFFF)
val TextBlack = Color(0xFF000000)
val TextGray = Color(0xFF888888)
val SuccessGreen = Color(0xFF28A745)
val PriceGold = Color(0xFFFFB800) // Yellow/Gold for pricing

@Composable
fun PlaygroundDashboardScreen(
    onNavigateMatches: () -> Unit = {},
    onNavigatePlaygrounds: () -> Unit = {},
    onNavigateWallet: () -> Unit = {},
    onNavigateProfile: () -> Unit = {},
    onNavigateNotifications: () -> Unit = {},
    onNavigateToPlaygroundDashboard: (String) -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    viewModel: PlaygroundDashboardViewModel = koinViewModel()
) {
    val userName by viewModel.userName.collectAsState()
    val dashboardState by viewModel.dashboardState.collectAsState()
    val sessionExpired by viewModel.sessionExpired.collectAsState()

    androidx.compose.runtime.LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            onNavigateToLogin()
        }
    }

    Scaffold(
        containerColor = BackgroundGray,
        bottomBar = { 
            PremiumBottomNavigation(
                currentRoute = "home_screen",
                onHomeClick = { /* Already on Home */ },
                onMatchesClick = onNavigateMatches,
                onPlaygroundsClick = onNavigatePlaygrounds,
                onWalletClick = onNavigateWallet,
                onProfileClick = onNavigateProfile
            ) 
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (val state = dashboardState) {
                is com.moveup.semicolonltd.core.util.Resource.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = PrimaryBlue
                    )
                }
                is com.moveup.semicolonltd.core.util.Resource.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.message ?: stringResource(Res.string.msg_error_generic_unknown), color = Color.Red)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadData() }) {
                            Text(stringResource(Res.string.action_retry))
                        }
                    }
                }
                is com.moveup.semicolonltd.core.util.Resource.Success -> {
                    val dashboard = state.data!!
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        // 1. Header
                        item {
                            HeaderSection(
                                userName = userName,
                                onNavigateNotifications = onNavigateNotifications
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // 2. Insights Section
                        item {
                            InsightsSection(insights = dashboard.insights)
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // 3. Playgrounds List Title
                        item {
                            Text(
                                text = stringResource(Res.string.title_playgrounds),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextBlack,
                                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 16.dp)
                            )
                        }

                        // 4. Real Playground Cards
                        items(dashboard.playgrounds.size) { index ->
                            val playground = dashboard.playgrounds[index]
                            PlaygroundCard(
                                playground = playground,
                                onClick = { onNavigateToPlaygroundDashboard(playground.id.toString()) }
                            )
                        }
                        
                        if (dashboard.playgrounds.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(200.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = stringResource(Res.string.no_playgrounds_found), color = TextGray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Components ---

@Composable
fun HeaderSection(
    userName: String,
    onNavigateNotifications: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp, start = 20.dp, end = 20.dp), // Top padding for status bar
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column {
            Text(
                text = stringResource(Res.string.title_my_dashboard),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.msg_welcome_user, userName.substringBefore(" ")),
                fontSize = 16.sp,
                color = TextGray
            )
        }

        // Notification Icon with Badge
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .clickable { onNavigateNotifications() }
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = stringResource(Res.string.action_notifications),
                modifier = Modifier.size(28.dp),
                tint = TextBlack
            )
            // Red Notification Dot
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(10.dp)
                    .background(Color.Red, CircleShape)
                    .border(2.dp, BackgroundGray, CircleShape) // Border to match background
            )
        }
    }
}

@Composable
fun InsightsSection(insights: com.moveup.semicolonltd.domain.model.OrganizerInsights) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = stringResource(Res.string.title_insights),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextBlack,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card 1: Total Games Hosted
            InsightCard(
                title = stringResource(Res.string.label_total_games_hosted),
                value = insights.totalGamesHosted.toString(),
                icon = Icons.Outlined.SportsEsports,
                bottomText = null, // Can be refined if API provides monthly stats
                modifier = Modifier.weight(1f)
            )

            // Card 2: Total Revenue
            InsightCard(
                title = stringResource(Res.string.label_total_revenue),
                value = insights.totalRevenue.toInt().toString(), // Using Int for cleaner UI
                icon = Icons.Outlined.AccountBalanceWallet,
                bottomText = null,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Small text below cards
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                contentDescription = null,
                tint = TextGray,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(Res.string.label_revenue_in_egp),
                fontSize = 14.sp,
                color = TextGray
            )
        }
    }
}

@Composable
fun InsightCard(
    title: String,
    value: String,
    icon: ImageVector,
    bottomText: String?,
    bottomTextColor: Color = TextGray,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(140.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    modifier = Modifier.weight(0.7f)
,
                            text = title,
                    fontSize = 12.sp,
                    color = TextGray,
                    lineHeight = 20.sp
                )
                Box(
                    modifier = Modifier.weight(0.3f)
                        .size(32.dp)
                        .background(PrimaryBlue.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column {
                Text(
                    text = value,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = TextBlack
                )
                if (bottomText != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bottomText,
                        fontSize = 12.sp,
                        color = bottomTextColor
                    )
                }
            }
        }
    }
}

@Composable
fun PlaygroundCard(
    playground: com.moveup.semicolonltd.domain.model.OrganizerPlayground,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = playground.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Info Rows
            InfoRow(label = stringResource(Res.string.label_total_revenue), value = "${playground.revenue} EGP")
            InfoRow(label = stringResource(Res.string.label_total_fees), value = "${playground.fees} EGP")
            InfoRow(label = stringResource(Res.string.label_total_games_hosted), value = playground.gamesHosted.toString())

            Spacer(modifier = Modifier.height(20.dp))

            // Action Button
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color.Black), // Use PrimaryBlue instead of fixed hex
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = stringResource(Res.string.action_view_dashboard_details), // Improved label
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold
                )
//                Spacer(modifier = Modifier.width(8.dp))
//                Icon(
//                    imageVector = Icons.Default.ArrowForward,
//                    contentDescription = null,
//                    modifier = Modifier.size(16.dp)
//                )
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = TextGray
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = PriceGold
        )
    }
}



