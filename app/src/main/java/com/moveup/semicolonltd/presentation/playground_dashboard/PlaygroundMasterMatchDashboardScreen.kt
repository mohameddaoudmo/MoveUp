package com.moveup.semicolonltd.presentation.playground_dashboard

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.presentation.common.PremiumBottomNavigation

// Colors (reusing from PlaygroundDashboardScreen or defining unique ones if necessary)
// Private colors to avoid conflicts with other files in the same package
private val LocalPrimaryBlue = Color(0xFF007AFF)
private val LocalAccentYellow = Color(0xFFFFC107)
private val LocalBgGray = Color(0xFFF7F7F9)
private val LocalTextGray = Color(0xFF8E8E93)
private val LocalTextDark = Color(0xFF1C1C1E)

private val UpcomingBg = Color(0xFFE5F0FF)
private val UpcomingText = LocalPrimaryBlue
private val CanceledBg = Color(0xFFFFE5E5)
private val CanceledText = Color(0xFFFF3B30)

// --- Mock Data ---
private val xLabels = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul")
private val blueData = listOf(12f, 8f, 14f, 24f, 28f, 21f, 24f)
private val yellowData = listOf(5f, 12f, 19f, 7f, 13f, 25f, 31f)

data class MatchItem(
    val title: String,
    val date: String,
    val organizer: String,
    val price: String,
    val fare: String? = null,
    val status: String // "Upcoming" or "Canceled"
)

private val matchList = listOf(
    MatchItem("Friday Night League", "Apr 5, 2024 , 2:00 PM : 3:00 PM", "5 a side @Mohamed alaa", "$93", "$7", "Upcoming"),
    MatchItem("Friday Night League", "Apr 5, 2024 , 2:00 PM : 3:00 PM", "5 a side @Mohamed alaa", "$93", "$7", "Canceled"),
    MatchItem("Friday Night League", "Apr 5, 2024 , 2:00 PM : 3:00 PM", "5 a side @Mohamed alaa", "$90", null, "Canceled")
)

@Composable
fun PlaygroundMasterMatchDashboardScreen(
    playgroundId: String,
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateMatches: () -> Unit,
    onNavigateWallet: () -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigateMatchDetails: (String) -> Unit = {},
    viewModel: PlaygroundMasterMatchDashboardViewModel = hiltViewModel()
) {
    var isLineChart by remember { mutableStateOf(true) }
    val userName by viewModel.userName.collectAsState()
    val state by viewModel.state.collectAsState()

    LaunchedEffect(playgroundId) {
        if (state.playgroundId != playgroundId) {
            viewModel.loadData(playgroundId)
        }
    }

    Scaffold(
        containerColor = LocalBgGray,
        bottomBar = { 
            PremiumBottomNavigation(
                currentRoute = "playground_master_dashboard",
                onHomeClick = onNavigateHome,
                onMatchesClick = onNavigateMatches,
                onPlaygroundsClick = { /* Already in a specific playground dashboard */ },
                onWalletClick = onNavigateWallet,
                onProfileClick = onNavigateProfile
            ) 
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Header
            item {
                MatchDashboardHeader(userName = userName)
            }

            if (state.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LocalPrimaryBlue)
                    }
                }
            } else if (state.error != null) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.error ?: stringResource(R.string.msg_error_load_dashboard), color = Color.Red)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadData(playgroundId, state.currentTab) }) {
                            Text(stringResource(R.string.action_retry))
                        }
                    }
                }
            } else {
                val data = state.data
                
                // Insights Summary Cards
                if (data != null) {
                    item {
                        val currency = data.matches.firstOrNull()?.currency ?: "GBP"
                        InsightsSection(
                            totalGames = data.insights.totalGamesHosted,
                            totalRevenue = data.insights.totalRevenue,
                            currency = currency
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                // Chart Section
                if (data != null) {
                    item {
                        val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                        val chartLabels = data.insights.chartData.map { getLocalizedMonth(it.month.take(3), isRtl) }
                        val gamesData = data.insights.chartData.map { it.gamesHosted.toFloat() }
                        val revenueData = data.insights.chartData.map { it.totalRevenue.toFloat() }
                        
                        ChartCard(
                            isLineChart = isLineChart,
                            onToggleChart = { isLineChart = it },
                            xLabels = if (chartLabels.isEmpty()) listOf("Jan") else chartLabels,
                            blueData = if (gamesData.isEmpty()) listOf(0f) else gamesData,
                            yellowData = if (revenueData.isEmpty()) listOf(0f) else revenueData
                        )
                    }
                }

                // Tabs
                item {
                    TabsSection(
                        selectedTab = if (state.currentTab == "upcoming") 0 else 1,
                        onTabSelected = { viewModel.setTab(it) }
                    )
                }

                // List Items
                if (data?.matches.isNullOrEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.matches_empty), color = LocalTextGray)
                        }
                    }
                } else {
                    items(data!!.matches) { match ->
                        MatchCard(match, onClickDetails = { onNavigateMatchDetails(match.id.toString()) })
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchDashboardHeader(userName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(R.string.title_my_dashboard),
                color = LocalPrimaryBlue,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.msg_welcome_user, userName.substringBefore(" ")),
                color = LocalTextGray,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Bell Icon with Notification Dot
        Box {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = stringResource(R.string.action_notifications),
                tint = LocalTextDark,
                modifier = Modifier.size(28.dp)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(10.dp)
                    .background(Color.Red, CircleShape)
                    .border(2.dp, LocalBgGray, CircleShape)
            )
        }
    }
}

@Composable
private fun ChartCard(
    isLineChart: Boolean,
    onToggleChart: (Boolean) -> Unit,
    xLabels: List<String>,
    blueData: List<Float>,
    yellowData: List<Float>
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Card Header & Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_games_revenue_performance),
                    color = LocalPrimaryBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                // Custom Toggle Switch
                Row(
                    modifier = Modifier
                        .border(1.dp, Color(0xFFE5E5EA), RoundedCornerShape(8.dp))
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Bar Chart Button
                    Box(
                        modifier = Modifier
                            .size(32.dp, 28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (!isLineChart) LocalPrimaryBlue else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onToggleChart(false) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = stringResource(R.string.label_bar_chart),
                            tint = if (!isLineChart) Color.White else LocalPrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    // Line Chart Button
                    Box(
                        modifier = Modifier
                            .size(32.dp, 28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isLineChart) LocalPrimaryBlue else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onToggleChart(true) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = stringResource(R.string.label_line_chart),
                            tint = if (isLineChart) Color.White else LocalPrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Legend
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(LocalPrimaryBlue, CircleShape))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.label_total_games_hosted), fontSize = 12.sp, color = LocalTextDark, fontWeight = FontWeight.Medium)

                Spacer(modifier = Modifier.width(24.dp))

                Box(modifier = Modifier.size(8.dp).background(LocalAccentYellow, CircleShape))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.label_total_revenue), fontSize = 12.sp, color = LocalTextDark, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // The Chart Canvas
            val textMeasurer = rememberTextMeasurer()
            val scrollState = rememberScrollState()
            
            val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
            val actualXLabels = if (isRtl) xLabels.reversed() else xLabels
            val actualBlueData = if (isRtl) blueData.reversed() else blueData
            val actualYellowData = if (isRtl) yellowData.reversed() else yellowData
            
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                ) {
                    // 1. Fixed Y-Axis
                    Canvas(
                        modifier = Modifier
                            .width(35.dp)
                            .fillMaxHeight()
                            .padding(bottom = 30.dp) // Match X-axis label height
                    ) {
                        val canvasHeight = size.height
                        val maxDataValue = (actualBlueData + actualYellowData).maxOrNull()?.let { if (it < 10f) 10f else it * 1.2f } ?: 35f
                        val maxValInt = maxDataValue.toInt()
                        val yLabels = listOf("0", "${maxValInt/3}", "${(maxValInt/3)*2}", "$maxValInt")
                        
                        yLabels.forEachIndexed { index, label ->
                            val yRatio = index.toFloat() / (yLabels.size - 1)
                            val yPos = canvasHeight - (yRatio * canvasHeight)
                            
                            drawText(
                                textMeasurer = textMeasurer,
                                text = label,
                                style = TextStyle(color = LocalTextGray, fontSize = 10.sp),
                                topLeft = Offset(0f, yPos - 8.dp.toPx())
                            )
                        }
                    }

                    // 2. Scrollable Plot Area
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .horizontalScroll(scrollState)
                    ) {
                        val totalWidth = (actualXLabels.size * 60).dp
                        
                        Crossfade(targetState = isLineChart, label = "chart_crossfade") { showLine ->
                            Canvas(
                                modifier = Modifier
                                    .width(totalWidth)
                                    .fillMaxHeight()
                                    .padding(bottom = 10.dp)
                            ) {
                                val canvasWidth = size.width
                                val canvasHeight = size.height
                                
                                val xAxisHeight = 30.dp.toPx()
                                val plotHeight = canvasHeight - xAxisHeight
                                
                                val horizontalPadding = 25.dp.toPx()
                                val drawWidth = canvasWidth - (2 * horizontalPadding)
                                
                                val maxDataValue = (actualBlueData + actualYellowData).maxOrNull()?.let { if (it < 10f) 10f else it * 1.2f } ?: 35f
                                
                                val xStep = if (actualXLabels.size > 1) drawWidth / (actualXLabels.size - 1) else drawWidth

                                // Draw X-Axis Labels
                                actualXLabels.forEachIndexed { index, label ->
                                    val xPos = horizontalPadding + (index * xStep)
                                    val textLayoutResult = textMeasurer.measure(
                                        text = label,
                                        style = TextStyle(color = LocalTextGray, fontSize = 10.sp)
                                    )
                                    val textWidth = textLayoutResult.size.width
                                    
                                    drawText(
                                        textLayoutResult = textLayoutResult,
                                        topLeft = Offset(xPos - (textWidth / 2), plotHeight + 6.dp.toPx())
                                    )
                                }

                                // Calculate coordinates for data
                                val getCoordinates = { data: List<Float> ->
                                    data.mapIndexed { index, value ->
                                        val x = horizontalPadding + (index * xStep)
                                        val y = plotHeight - ((value / maxDataValue) * plotHeight)
                                        Offset(x, y)
                                    }
                                }

                                val bluePoints = getCoordinates(actualBlueData)
                                val yellowPoints = getCoordinates(actualYellowData)

                                if (showLine) {
                                    // --- DRAW LINE CHART ---
                                    val drawSmoothLine = { points: List<Offset>, color: Color, isDashed: Boolean ->
                                        if (points.isNotEmpty()) {
                                            val path = Path().apply {
                                                moveTo(points.first().x, points.first().y)
                                                for (i in 0 until points.size - 1) {
                                                    val p1 = points[i]
                                                    val p2 = points[i + 1]
                                                    val cx = (p1.x + p2.x) / 2
                                                    cubicTo(cx, p1.y, cx, p2.y, p2.x, p2.y)
                                                }
                                            }
                                            drawPath(
                                                path = path,
                                                color = color,
                                                style = Stroke(
                                                    width = 2.dp.toPx(),
                                                    pathEffect = if (isDashed) PathEffect.dashPathEffect(floatArrayOf(15f, 10f), 0f) else null
                                                )
                                            )
                                        }
                                    }

                                    drawSmoothLine(yellowPoints, LocalAccentYellow, true)
                                    drawSmoothLine(bluePoints, LocalPrimaryBlue, false)

                                } else {
                                    // --- DRAW BAR CHART ---
                                    val barWidth = 10.dp.toPx()
                                    val spacing = 4.dp.toPx()
                                    
                                    for (i in bluePoints.indices) {
                                        val bX = bluePoints[i].x
                                        val bY = bluePoints[i].y
                                        val yY = yellowPoints[i].y
                                        
                                        // Yellow Bar
                                        drawRoundRect(
                                            color = LocalAccentYellow,
                                            topLeft = Offset(bX - barWidth - (spacing/2f), yY),
                                            size = Size(barWidth, plotHeight - yY),
                                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                        )
                                        
                                        // Blue Bar
                                        drawRoundRect(
                                            color = LocalPrimaryBlue,
                                            topLeft = Offset(bX + (spacing/2f), bY),
                                            size = Size(barWidth, plotHeight - bY),
                                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Scroll Indicator (Blue line with arrow)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(LocalPrimaryBlue)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForwardIos,
                        contentDescription = null,
                        tint = LocalPrimaryBlue,
                        modifier = Modifier.size(12.dp).graphicsLayer { scaleX = if (isRtl) -1f else 1f }
                    )
                }
            }
        }
    }
}

@Composable
private fun TabsSection(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val tabs = listOf(stringResource(R.string.matches_upcoming), stringResource(R.string.tab_history))
        
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onTabSelected(index) }
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected) LocalPrimaryBlue else LocalTextGray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                // Custom indicator
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .height(3.dp)
                            .width(80.dp) // Specific width to match design
                            .background(LocalPrimaryBlue, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    )
                } else {
                    Spacer(modifier = Modifier.height(3.dp)) // Maintain layout height
                }
            }
        }
    }
    // Very subtle divider line spanning the width
    HorizontalDivider(color = Color(0xFFE5E5E5), thickness = 1.dp, modifier = Modifier.padding(bottom = 16.dp))
}

@Composable
private fun InsightsSection(totalGames: Int, totalRevenue: Double, currency: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        InsightCard(
            title = stringResource(R.string.label_total_games_hosted),
            value = totalGames.toString(),
            icon = Icons.Outlined.SportsEsports,
            modifier = Modifier.weight(1f)
        )
        InsightCard(
            title = stringResource(R.string.label_revenue_currency, currency),
            value = totalRevenue.toInt().toString(),
            icon = Icons.Outlined.AccountBalanceWallet,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun InsightCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(130.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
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
                    text = title,
                    fontSize = 12.sp,
                    color = LocalTextGray,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(LocalPrimaryBlue.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = LocalPrimaryBlue,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = LocalTextDark
            )
        }
    }
}

@Composable
private fun MatchCard(match: com.moveup.semicolonltd.domain.model.Match, onClickDetails: () -> Unit) {
    val statusClean = match.status.trim().lowercase()
    val isCanceled = statusClean == "canceled" || statusClean == "cancelled"
    val displayStatus = if (isCanceled) stringResource(R.string.label_status_canceled) else stringResource(R.string.label_status_upcoming)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Row: Title and Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = LocalTextDark
                )

                Box(
                    modifier = Modifier
                        .background(
                            color = if (isCanceled) CanceledBg else UpcomingBg,
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = displayStatus,
                        color = if (isCanceled) CanceledText else UpcomingText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Info Rows & Pricing
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Date/Time
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = LocalTextGray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        val formattedDate = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchDate(match.date)
                        val formattedStart = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchTime(match.startTime)
                        val formattedDateTime = stringResource(R.string.format_match_date_time, formattedDate, formattedStart)
                        Text(text = formattedDateTime, color = LocalTextGray, fontSize = 13.sp)
                    }
                    // Organizer
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Person, contentDescription = null, tint = LocalTextGray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        val playersSideTxt = stringResource(R.string.format_players_side, match.playersPerSide)
                        val organizerName = "${match.organizer?.firstName ?: ""} ${match.organizer?.lastName ?: ""}".trim()
                        val finalOrganizerName = if(organizerName.isEmpty()) stringResource(R.string.role_match_organizer) else organizerName
                        
                        // Using a similar format as Player flow, but handled through mapped string resources is safer for RTL
                        // So we use stringResource to combine them, or string interpolation
                        val organizerLabel = "$playersSideTxt • @$finalOrganizerName"
                        Text(text = organizerLabel, color = LocalTextGray, fontSize = 13.sp)
                    }
                }
                
                // Pricing
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.format_price, match.currency, match.price),
                        color = LocalAccentYellow,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (match.totalPrice != null && match.totalPrice > 0) {
                        Text(
                            text = stringResource(R.string.format_total_price_label, match.currency, match.totalPrice),
                            color = LocalTextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Button
            OutlinedButton(
                onClick = onClickDetails,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE5E5EA)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LocalTextDark)
            ) {
                Text(stringResource(R.string.match_card_view_details), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMatchDashboard() {
    PlaygroundMasterMatchDashboardScreen(
        playgroundId = "1",
        onNavigateBack = {},
        onNavigateHome = {},
        onNavigateMatchDetails = {},
        onNavigateMatches = {},
        onNavigateWallet = {},
        onNavigateProfile = {}
    )
}

private fun getLocalizedMonth(month: String, isRtl: Boolean): String {
    if (!isRtl) return month
    return when(month.lowercase().take(3)) {
        "jan" -> "يناير"
        "feb" -> "فبراير"
        "mar" -> "مارس"
        "apr" -> "أبريل"
        "may" -> "مايو"
        "jun" -> "يونيو"
        "jul" -> "يوليو"
        "aug" -> "أغسطس"
        "sep" -> "سبتمبر"
        "oct" -> "أكتوبر"
        "nov" -> "نوفمبر"
        "dec" -> "ديسمبر"
        else -> month
    }
}
