package com.moveup.semicolonltd.presentation.playground_dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import androidx.compose.ui.res.stringResource
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.domain.model.Match

// --- Colors ---
private val MatchesPrimaryBlue = Color(0xFF007AFF)
private val MatchesBackgroundGray = Color(0xFFF7F7F9)
private val MatchesTextDark = Color(0xFF1D1D1D)
private val MatchesTextGray = Color(0xFF8E8E93)
private val MatchesRibbonYellow = Color(0xFFFFC107)

@Composable
fun PlaygroundMasterMatchesScreen(
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onMatchesClick: () -> Unit = {},
    onPlaygroundsClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onNavigateNotifications: () -> Unit = {},
    onAddMatchClick: () -> Unit = {},
    onMatchClick: (String) -> Unit = {},
    onDuplicateClick: (String) -> Unit = {},
    viewModel: PlaygroundMasterMatchesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        modifier = Modifier.safeDrawingPadding(),
        containerColor = MatchesBackgroundGray,
        topBar = { TopHeader(onBackClick, onAddMatchClick, onNavigateNotifications) },
        bottomBar = {
            com.moveup.semicolonltd.presentation.common.PremiumBottomNavigation(
                currentRoute = "matches_screen",
                onHomeClick = onHomeClick,
                onMatchesClick = onMatchesClick,
                onPlaygroundsClick = onPlaygroundsClick,
                onWalletClick = onWalletClick,
                onProfileClick = onProfileClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MatchesPrimaryBlue
                    )
                }
                state.error != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.error ?: stringResource(R.string.msg_error_generic_unknown), color = Color.Red)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadMatches() }) {
                            Text(stringResource(R.string.action_retry))
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            SearchBar(
                                text = state.searchQuery,
                                onValueChange = { viewModel.onSearchQueryChanged(it) },
                                onClear = { viewModel.onSearchQueryChanged("") }
                            )
                        }

                        if (state.matches.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 50.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = stringResource(R.string.msg_no_matches_organized), color = MatchesTextGray)
                                }
                            }
                        } else {
                            items(state.matches.size) { index ->
                                // Trigger paging when close to bottom
                                if (index >= state.matches.size - 1 && !state.isLastPage && !state.isLoading) {
                                    LaunchedEffect(state.matches.size) {
                                        viewModel.loadNextPage()
                                    }
                                }
                                MatchCard(
                                    match = state.matches[index],
                                    onMatchClick = { onMatchClick(state.matches[index].id.toString()) },
                                    onDuplicateClick = { onDuplicateClick(state.matches[index].id.toString()) }
                                )
                            }
                            
                            if (state.isLoading && state.matches.isNotEmpty()) {
                                item {
                                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = MatchesPrimaryBlue, modifier = Modifier.size(24.dp))
                                    }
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
private fun TopHeader(
    onBackClick: () -> Unit,
    onAddMatchClick: () -> Unit,
    onNavigateNotifications: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MatchesBackgroundGray)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back Button & Title
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                contentDescription = stringResource(R.string.action_back),
                tint = MatchesTextDark,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onBackClick() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.matches_title),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MatchesTextDark
            )
        }

        // Right Actions (Add & Filter & Notification)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Notification Icon
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = stringResource(R.string.action_notifications),
                tint = MatchesTextDark,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onNavigateNotifications() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            // Add Button (Circle Outline)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .border(1.dp, MatchesTextDark, CircleShape)
                    .clickable { onAddMatchClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.action_add),
                    tint = MatchesTextDark,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            // Filter Button
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = stringResource(R.string.action_filter),
                tint = MatchesTextDark,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { /* Handle Filter */ }
            )
        }
    }
}

@Composable
private fun SearchBar(
    text: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = stringResource(R.string.search_title),
            tint = MatchesTextGray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (text.isEmpty()) {
                Text(
                    text = stringResource(R.string.hint_search_matches),
                    color = MatchesTextGray,
                    fontSize = 15.sp
                )
            }
            BasicTextField(
                value = text,
                onValueChange = onValueChange,
                textStyle = androidx.compose.ui.text.TextStyle(
                    fontSize = 15.sp,
                    color = MatchesTextDark
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (text.isNotEmpty()) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.content_desc_clear),
                tint = MatchesTextDark,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onClear() }
            )
        }
    }
}

@Composable
private fun MatchCard(match: Match, onMatchClick: () -> Unit, onDuplicateClick: () -> Unit) {
    // Custom Colors based on the user's snippet
    val PriceGold = Color(0xFFFFC400) // Gold/Yellow for price
    val TextGrey = Color(0xFF9E9E9E) // Standard grey for secondary text
    val CardBackground = Color.White

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onMatchClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            // --- Top Row: Title ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- Middle Row 1: Date and Price ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Outlined.Schedule,
                    contentDescription = "Time",
                    tint = TextGrey,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                // Format: Apr 5, 2024 , 2:00 PM : 3:00 PM
                val formattedDate = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchDate(match.date)
                val formattedStart = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchTime(match.startTime)
                val formattedEnd = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchTime(match.endTime)
                Text(
                    text = "$formattedDate , $formattedStart : $formattedEnd",
                    fontSize = 13.sp,
                    color = TextGrey,
                    modifier = Modifier.weight(1f) // Push price to the end
                )
                // Pricing
                Text(
                    text = "${match.currency}${match.price}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PriceGold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- Middle Row 2: Organizer Info ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Outlined.Person,
                    contentDescription = "Person",
                    tint = TextGrey,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                // "5 a side @OrganizerName"
                val organizerName = "${match.organizer?.firstName ?: ""} ${match.organizer?.lastName ?: ""}".trim()
                val finalOrganizerName = if(organizerName.isEmpty()) stringResource(R.string.role_match_organizer) else organizerName
                Text(
                    text = "${match.playersPerSide} a side @$finalOrganizerName",
                    fontSize = 13.sp,
                    color = TextGrey
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Bottom Row: Button ---
            OutlinedButton(
                onClick = onMatchClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFE0E0E0)), // Light grey border
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = stringResource(R.string.action_view_match),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// --- Custom Ribbon Shape ---
private class RibbonShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            moveTo(0f, 0f)                     // Top-Left
            lineTo(size.width, 0f)             // Top-Right
            lineTo(size.width, size.height)    // Bottom-Right
            lineTo(size.width / 2f, size.height - 25f) // Bottom-Center (The Cutout)
            lineTo(0f, size.height)            // Bottom-Left
            close()
        }
        return Outline.Generic(path)
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPlaygroundMasterMatchesScreen() {
    // Cannot easily preview due to ViewModel, but we can preview just the card or decouple the layout later.
}
