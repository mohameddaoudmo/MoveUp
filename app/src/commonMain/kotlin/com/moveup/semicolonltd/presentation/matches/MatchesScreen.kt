package com.moveup.semicolonltd.presentation.matches

import androidx.compose.foundation.BorderStroke
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults

import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
 // Ensure R is imported
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.presentation.common.HomeBottomNavigation

// Colors
val PrimaryBlue = Color(0xFF007AFF) // Re-defining to match
val TextDark = Color(0xFF111111)
val TextGray = Color(0xFF757575)



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchesScreen(
    viewModel: MatchesViewModel = koinViewModel(),
    onNavigateToMatchDetails: (String) -> Unit,
    onHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onWalletClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    LaunchedEffect(Unit) {
        viewModel.loadMatches()
    }
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    var selectedOption by remember { mutableStateOf("Upcoming") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        stringResource(Res.string.matches_title), 
                        color = Color.Black, 
                        style = MaterialTheme.typography.headlineSmall
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            HomeBottomNavigation(
                currentRoute = "matches",
                onHomeClick = onHomeClick,
                onSearchClick = onSearchClick,
                onMatchesClick = {}, // Already on matches
                onWalletClick = onWalletClick,
                onProfileClick = onProfileClick
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        val pullRefreshState = rememberPullToRefreshState()

        com.moveup.semicolonltd.presentation.common.KmpPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            state = pullRefreshState
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                // Segmented Control
                item {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                            .background(Color(0xFFF0F0F0), RoundedCornerShape(12.dp))
                            .padding(4.dp)
                    ) {
                        TabButton(
                            text = stringResource(Res.string.matches_upcoming),
                            isSelected = selectedOption == "Upcoming", 
                            modifier = Modifier.weight(1f)
                        ) {
                            selectedOption = "Upcoming"
                        }
                        TabButton(
                            text = stringResource(Res.string.matches_played),
                            isSelected = selectedOption == "Played", 
                            modifier = Modifier.weight(1f)
                        ) {
                            selectedOption = "Played"
                        }
                        TabButton(
                            text = stringResource(Res.string.matches_organized),
                            isSelected = selectedOption == "Organized", 
                            modifier = Modifier.weight(1f)
                        ) {
                            selectedOption = "Organized"
                        }
                    }
                }

                // Match List
                val matches = when (selectedOption) {
                    "Upcoming" -> uiState.upcomingMatches
                    "Played" -> uiState.playedMatches
                    "Organized" -> uiState.organizedMatches
                    else -> emptyList()
                }

                if (uiState.isLoading && matches.isEmpty()) {
                     // Loading State
                     items(5) {
                         MatchItemShimmer()
                     }
                } else if (matches.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(Res.string.matches_empty), 
                                color = TextGray,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(matches) { match ->
                        PlayerMatchCard(
                             match = match,
                             onViewDetails = { onNavigateToMatchDetails(match.id.toString()) }
                        )
                    }
                }
                
                item { Spacer(modifier = Modifier.height(20.dp)) }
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



