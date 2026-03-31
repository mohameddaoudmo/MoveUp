package com.moveup.semicolonltd.presentation.playground_dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.moveup.semicolonltd.presentation.common.BottomNavRoute
import com.moveup.semicolonltd.presentation.common.UnifiedBottomNavigationBar
import com.moveup.semicolonltd.presentation.playground_dashboard.components.DashboardHeader
import com.moveup.semicolonltd.presentation.playground_dashboard.components.GameCard
import com.moveup.semicolonltd.presentation.playground_dashboard.components.PerformanceCard
import com.moveup.semicolonltd.presentation.playground_dashboard.model.GameSession
import com.moveup.semicolonltd.presentation.playground_dashboard.model.GameStatus

@Composable
fun PlaygroundDashboardScreen(
    onNavigateMatches: () -> Unit = {},
    onNavigatePlaygrounds: () -> Unit = {},
    onNavigateWallet: () -> Unit = {},
    onNavigateProfile: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Upcoming", "Pending", "History")

    Scaffold(
        containerColor = Color(0xFFF8FAFC),
        bottomBar = {
            UnifiedBottomNavigationBar(
                currentRoute = BottomNavRoute.Home.route,
                onHomeClick = { /* Already on Home */ },
                onSearchClick = {},
                onMatchesClick = onNavigateMatches,
                onWalletClick = onNavigateWallet,
                onProfileClick = onNavigateProfile,
                isManager = true,
                onPlaygroundsClick = onNavigatePlaygrounds
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8FAFC))
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            item { DashboardHeader() }
            item { PerformanceCard() }
            
            // Tab Selection Row
            item {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = Color(0xFF007AFF),
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            height = 3.dp,
                            color = Color(0xFF007AFF)
                        )
                    },
                    divider = {}
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { 
                                Text(
                                    title, 
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selectedTab == index) Color(0xFF007AFF) else Color.Gray
                                ) 
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Game Cards List
            items(getMockDataForTab(selectedTab)) { game ->
                GameCard(game)
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

// --- Helper for Mock Data ---

fun getMockDataForTab(tabIndex: Int): List<GameSession> {
    val status = when(tabIndex) {
        0 -> GameStatus.Upcoming
        1 -> GameStatus.Pending
        else -> GameStatus.Cancelled
    }
    return listOf(
        GameSession("Friday Night League", "Apr 5, 2024", "2:00 PM : 3:00 PM", "5 a side", "Mohamed alaa", "$12", status),
        GameSession("Friday Night League", "Apr 5, 2024", "2:00 PM : 3:00 PM", "5 a side", "Mohamed alaa", "$10", status)
    )
}
