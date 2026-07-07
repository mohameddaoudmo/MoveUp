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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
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

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource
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
    onCancelClick: (Int) -> Unit = {},
    viewModel: PlaygroundMasterMatchesViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showCancelDialog by remember { mutableStateOf<com.moveup.semicolonltd.domain.model.Match?>(null) }

    if (showCancelDialog != null) {
        CancelMatchDialog(
            onConfirm = {
                showCancelDialog?.let { viewModel.cancelMatch(it.id) }
                showCancelDialog = null
            },
            onDismiss = { showCancelDialog = null }
        )
    }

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
                state.isLoading && state.matches.isEmpty() -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = MatchesPrimaryBlue
                    )
                }
                state.error != null && state.matches.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.error ?: stringResource(Res.string.msg_error_generic_unknown), color = Color.Red)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadMatches() }) {
                            Text(stringResource(Res.string.action_retry))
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
                                    Text(text = stringResource(Res.string.msg_no_matches_organized), color = MatchesTextGray)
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
                                    onDuplicateClick = { onDuplicateClick(state.matches[index].id.toString()) },
                                    onCancelClick = { showCancelDialog = state.matches[index] }
                                )
                            }
                            
                            if (state.isLoading) {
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
                contentDescription = stringResource(Res.string.action_back),
                tint = MatchesTextDark,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onBackClick() }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = stringResource(Res.string.matches_title),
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
                contentDescription = stringResource(Res.string.action_notifications),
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
                    contentDescription = stringResource(Res.string.action_add),
                    tint = MatchesTextDark,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            // Filter Button
            Icon(
                imageVector = Icons.Outlined.Tune,
                contentDescription = stringResource(Res.string.action_filter),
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
            contentDescription = stringResource(Res.string.search_title),
            tint = MatchesTextGray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))

        Box(modifier = Modifier.weight(1f)) {
            if (text.isEmpty()) {
                Text(
                    text = stringResource(Res.string.hint_search_matches),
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
                contentDescription = stringResource(Res.string.content_desc_clear),
                tint = MatchesTextDark,
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onClear() }
            )
        }
    }
}

@Composable
private fun MatchCard(
    match: Match, 
    onMatchClick: () -> Unit, 
    onDuplicateClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val CardBackground = Color.White
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onMatchClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Column {
            // 1. Header with Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                AsyncImage(
                    model = match.playground.image.ifEmpty { Res.drawable.playgroundplaceholder },
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                // Status Badge Overlay (Optional: Top-Right)
                if (match.status.lowercase() != "active" && match.status.lowercase() != "open") {
                    Box(
                        modifier = Modifier
                            .padding(12.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        StatusBadge(status = match.status)
                    }
                }

                // Ribbon Date Plate
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 24.dp)
                        .width(64.dp)
                        .height(72.dp)
                        .background(MatchesRibbonYellow, RibbonShape()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        val dayStr = try {
                            val cleanDate = if (match.date.length >= 10) match.date.substring(0, 10) else match.date
                            val parts = cleanDate.split("-")
                            val day = parts[2].padStart(2, '0')
                            val month = parts[1].toInt()
                            val months = arrayOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
                            val monthStr = months.getOrElse(month - 1) { "TBD" }
                            "$day $monthStr"
                        } catch (e: Exception) {
                            "TBD"
                        }

                        val timeStr = try {
                            val parts = match.startTime.split(":")
                            val hour24 = parts[0].toInt()
                            val minute = parts.getOrNull(1) ?: "00"
                            val ampm = if (hour24 < 12) "AM" else "PM"
                            val hour12 = when {
                                hour24 == 0 -> 12
                                hour24 > 12 -> hour24 - 12
                                else -> hour24
                            }
                            "$hour12:${minute.padStart(2, '0')}$ampm"
                        } catch (e: Exception) {
                            "TBD"
                        }

                        Text(
                            text = dayStr,
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Text(
                            text = timeStr,
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // 2. Info Section
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // Row 1: Title and Price
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = match.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )

                    // Pricing (Total)
                    val displayPrice = match.totalPrice ?: match.price.toDoubleOrNull() ?: 0.0
                    Text(
                        text = "$${kotlin.math.round(displayPrice).toLong()}", // Using $ based on screenshot
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MatchesPrimaryBlue
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Row 2: Location and Players
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Location
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MatchesTextGray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = match.playground.city.ifEmpty { match.playground.address.ifEmpty { "Location" } },
                        fontSize = 14.sp,
                        color = MatchesTextGray
                    )
                    
                    Spacer(modifier = Modifier.width(24.dp))
                    
                    // Players
                    Icon(
                        imageVector = Icons.Outlined.People,
                        contentDescription = null,
                        tint = MatchesTextGray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${match.playersCount ?: 0}/${match.playersPerSide * 2}",
                        fontSize = 14.sp,
                        color = MatchesTextGray
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // View Details
                    OutlinedButton(
                        onClick = onMatchClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, MatchesPrimaryBlue),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MatchesPrimaryBlue)
                    ) {
                        Text(text = stringResource(Res.string.action_view_match), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    if (match.status.lowercase() !in listOf("cancelled", "canceled")) {
                        // Duplicate
                        Button(
                            onClick = onDuplicateClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MatchesPrimaryBlue, contentColor = Color.White)
                        ) {
                            Text(text = stringResource(Res.string.action_duplicate), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val (backgroundColor, textColor, labelId) = when (status.lowercase()) {
        "completed", "done" -> Triple(Color(0xFFE8F5E9), Color(0xFF4CAF50), Res.string.status_done)
        "cancelled", "canceled" -> Triple(Color(0xFFFFEBEE), Color(0xFFF44336), Res.string.status_canceled)
        "open", "active" -> Triple(Color(0xFFE3F2FD), Color(0xFF2196F3), Res.string.status_in_progress)
        else -> Triple(Color(0xFFEEEEEE), Color(0xFF666666), Res.string.status_pending) // Default
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = stringResource(labelId),
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CancelMatchDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.dialog_cancel_match_title), fontWeight = FontWeight.Bold) },
        text = { Text(stringResource(Res.string.dialog_cancel_match_desc)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF3B30))
            ) {
                Text(stringResource(Res.string.dialog_cancel_match_primary), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.action_back))
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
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



