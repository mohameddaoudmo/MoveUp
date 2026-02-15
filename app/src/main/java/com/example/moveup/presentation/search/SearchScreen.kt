package com.example.moveup.presentation.search

import com.example.moveup.presentation.search.components.FilterMatchesSheetContent
import com.example.moveup.presentation.search.components.FilterPlaygroundsSheetContent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.moveup.presentation.common.HomeBottomNavigation
import com.example.moveup.R
import com.example.moveup.domain.repository.MatchFilters
import com.example.moveup.domain.repository.PlaygroundFilters
import com.example.moveup.presentation.home.GameCardItem
import com.example.moveup.presentation.home.UiState
import com.example.moveup.presentation.playgrounds.PlaygroundCardItem
import kotlinx.coroutines.delay

// --- Color Palette ---
val BrandBlue = Color(0xFF007AFF)
val BrandGold = Color(0xFFFFCC00)
val LightBlueBg = Color(0xFFE9F2FF)
val DarkText = Color(0xFF002D62)
val TextGray = Color(0xFF8E8E93)

val BackgroundWhite = Color(0xFFF9F9F9)


@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SportsAppSearchScreen(
    initialTab: String = "matches",
    guestLatitude: Double? = null,
    guestLongitude: Double? = null,
    onHomeClick: () -> Unit,
    onSportsClick: () -> Unit,
    onWalletClick: () -> Unit,
    onProfileClick: () -> Unit,
    onPlaygroundClick: (String) -> Unit = {},
    onMatchClick: (String) -> Unit = {},
    viewModel: SearchViewModel = hiltViewModel()
) {
    // Get coords from user profile if logged in (SearchViewModel already has access to user repository implicitly via injection if needed, 
    // but here we might rely on a user profile state if available or just use passed args if guest.
    // However, SearchViewModel doesn't expose UserProfile yet.
    // Let's assume we use guest params if provided, OR we rely on Home passing them correctly even for signed-in users if that's how nav works.
    // BUT the user request says: "depend on the data that i got from homeScreen if it guuest mode and from User data if i signed".
    
    // So we need to observe user data here or in VM. 
    // To keep it clean, let's inject UserPreferences or similar in VM and expose location.
    // But for now let's add the params.
    
    LaunchedEffect(guestLatitude, guestLongitude) {
        if (guestLatitude != null && guestLongitude != null) {
            viewModel.updateLocation(guestLatitude, guestLongitude)
        }
    }
    var selectedTab by remember { mutableIntStateOf(if (initialTab == "playgrounds") 1 else 0) }
    var showFilterSheet by remember { mutableStateOf(false) }
    
    val matchesState by viewModel.matchesState.collectAsState()
    val playgroundsState by viewModel.playgroundsState.collectAsState()
    val matchFilters by viewModel.matchFilters.collectAsState()
    val playgroundFilters by viewModel.playgroundFilters.collectAsState()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Lifted search state
    var searchQuery by remember { mutableStateOf("") }
    
    // Sync search query with current filters when tab changes or filters update externally
    LaunchedEffect(selectedTab, playgroundFilters.query) {
        if (selectedTab == 1) {
            if (searchQuery != playgroundFilters.query) {
                searchQuery = playgroundFilters.query ?: ""
            }
        }
    }
    val listState = rememberLazyListState()
    
    // Track search bar visibility based on scroll direction logic removed
    
    // Pagination detection logic
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index
                val totalItems = layoutInfo.totalItemsCount
                if (lastVisibleItemIndex != null && lastVisibleItemIndex >= totalItems - 2) {
                    if (selectedTab == 0 && matchesState is UiState.Success) {
                        viewModel.loadNextMatchPage()
                    } else if (selectedTab == 1 && playgroundsState is UiState.Success) {
                        viewModel.loadNextPlaygroundPage()
                    }
                }
            }
    }

    val isMatchFilterActive = matchFilters.let {
        it.playersPerSide != null || it.price != null || it.startTime != null || 
        it.endTime != null || it.gender != null || it.date != null
    }

    val isPlaygroundFilterActive = playgroundFilters.let {
        it.accessibility != null || it.radius != null || it.surfaceType != null || 
        it.playersPerSide != null
    }

    Scaffold(
        modifier = Modifier.systemBarsPadding().background(BackgroundWhite),
        topBar = { 
            SearchTopBar(
                onFilterClick = { showFilterSheet = true },
                isFilterActive = if (selectedTab == 0) isMatchFilterActive else isPlaygroundFilterActive
            ) 
        },
        bottomBar = {
            HomeBottomNavigation(
                currentRoute = "search",
                onHomeClick = onHomeClick,
                onSearchClick = {},
                onSportsClick = onSportsClick,
                onWalletClick = onWalletClick,
                onProfileClick = onProfileClick
            )
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(BackgroundWhite)
        ) {
            // LazyColumn with content including header
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Item (Search, Title, Tabs)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(BackgroundWhite)
                    ) {
                        SearchBarSection(
                            query = searchQuery,
                            onQueryChange = { newQuery ->
                                searchQuery = newQuery
                                // Update ViewModel to trigger unified search on both tabs
                                viewModel.updateSearchQuery(newQuery)
                            },
                            onSearch = { 
                                // Hide keyboard, force search
                            },
                            onClear = {
                                searchQuery = ""
                                // Clear search in ViewModel
                                viewModel.updateSearchQuery("")
                            }
                        )
                        
                        // Section Title
                        Text(
                            text = if (selectedTab == 0) stringResource(R.string.tab_matches) else stringResource(R.string.tab_playgrounds),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                        
                        // TabSwitcher
                        TabSwitcher(selectedTab) { selectedTab = it }
                    }
                }

                // Spacer for visual breathing room
                // item {
                //    Spacer(Modifier.height(8.dp))
                // }

                // Content Items (Based on selected tab)
                if (selectedTab == 0) {
                    matchesListItems(
                        matchesState = matchesState,
                        onRetry = { viewModel.loadMatches() },
                        onClaimSpot = onMatchClick
                    )
                } else {
                    playgroundsListItems(
                        playgroundsState = playgroundsState,
                        onRetry = { viewModel.loadPlaygrounds() },
                        onPlaygroundClick = onPlaygroundClick
                    )
                }
            }
        }

        // Bottom Sheet Logic (unchanged)
        if (showFilterSheet) {
            ModalBottomSheet(
                modifier = Modifier.padding(top = 15.dp).systemBarsPadding(),
                onDismissRequest = { showFilterSheet = false },
                sheetState = sheetState,
                containerColor = Color.White,
                dragHandle = { BottomSheetDragHandle() }
            ) {
                if (selectedTab == 0) {
                     FilterMatchesSheetContent(
                         initialFilters = matchFilters,
                         onApply = { filters ->
                             viewModel.updateMatchFilters(filters)
                             showFilterSheet = false
                         },
                         onReset = {
                             viewModel.updateMatchFilters(MatchFilters())
                         }
                     )
                } else {
                    FilterPlaygroundsSheetContent(
                         initialFilters = playgroundFilters,
                         onApply = { filters ->
                            viewModel.updatePlaygroundFilters(filters)
                            showFilterSheet = false
                        },
                        onReset = {
                            viewModel.updatePlaygroundFilters(PlaygroundFilters())
                        }
                    )
                }
            }
        }
    }
}


// --- LazyListScope Extension Functions for Content ---
// These replace the standalone Composables with independent LazyColumns

fun LazyListScope.matchesListItems(
    matchesState: UiState<com.example.moveup.domain.model.PaginatedMatches>,
    onRetry: () -> Unit,
    onClaimSpot: (String) -> Unit
) {
    when (matchesState) {
        is UiState.Loading -> {
            items(5) {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    com.example.moveup.presentation.common.GameCardShimmer()
                }
            }
        }
        is UiState.Success -> {
            val matches = matchesState.data.matches
            if (matches.isEmpty()) {
                item { EmptyStateView(stringResource(R.string.profile_no_matches)) }
            } else {
                items(matches) { match ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        GameCardItem(
                            gameId = match.id.toString(),
                            title = match.name,
                            hostName = "${match.organizer.firstName} ${match.organizer.lastName}",
                            distance = match.distance?.let { String.format("%.1f Km", it / 1000) } ?: "N/A",
                            players = "${match.playersCount}/${match.playersPerSide * 2}",
                            price = "$${match.price}",
                            imageUrl = match.playground.image,
                            date = match.date,
                            time = match.startTime,
                            onClaimSpot = onClaimSpot
                        )
                    }
                }
                // Pagination Loading Indicator
                if (matchesState.data.pagination.currentPage < matchesState.data.pagination.lastPage) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = BrandBlue, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
        is UiState.Error -> {
            item { ErrorView(message = matchesState.message, onRetry = onRetry) }
        }
        else -> {}
    }
}

fun LazyListScope.playgroundsListItems(
    playgroundsState: UiState<com.example.moveup.domain.model.PaginatedPlaygrounds>,
    onRetry: () -> Unit,
    onPlaygroundClick: (String) -> Unit
) {
    when (playgroundsState) {
        is UiState.Loading -> {
            items(5) {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    com.example.moveup.presentation.common.PlaygroundCardShimmer()
                }
            }
        }
        is UiState.Success -> {
            val playgrounds = playgroundsState.data.playgrounds
            if (playgrounds.isEmpty()) {
                item { EmptyStateView(stringResource(R.string.no_playgrounds_found)) }
            } else {
                items(playgrounds) { playground ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                         PlaygroundCardItem(
                            playground = playground,
                            onClick = { onPlaygroundClick(playground.id.toString()) }
                        )
                    }
                }
                // Pagination Loading Indicator
                if (playgroundsState.data.pagination.currentPage < playgroundsState.data.pagination.lastPage) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = BrandBlue, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
        }
        is UiState.Error -> {
            item { ErrorView(message = playgroundsState.message, onRetry = onRetry) }
        }
        else -> {}
    }
}

// --- Top Components ---

@Composable
fun SearchTopBar(onFilterClick: () -> Unit, isFilterActive: Boolean = false) {
    Row(
        modifier = Modifier.background(BackgroundWhite)
            .fillMaxWidth()
            .padding(top =16.dp, start = 16.dp , bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
         Spacer(modifier = Modifier.size(24.dp)) // Placeholder for centering title if needed
        Text(stringResource(R.string.search_title), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkText)
        Box(modifier = Modifier.clickable { onFilterClick() }) {
            IconButton(onClick = onFilterClick) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = BrandGold)
            }
            if (isFilterActive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 10.dp)
                        .size(8.dp)
                        .background(Color.Red, CircleShape)
                )
            }
        }
    }
}

@Composable
fun SearchBarSection(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        placeholder = { Text(stringResource(R.string.hint_search), color = Color.Gray, fontSize = 14.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
        trailingIcon = { 
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Black)
                }
            }
        },
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        maxLines = 1,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            imeAction = androidx.compose.ui.text.input.ImeAction.Search
        ),
        keyboardActions = androidx.compose.foundation.text.KeyboardActions(
            onSearch = { onSearch() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color.White,
            focusedContainerColor = Color.White,
            unfocusedBorderColor = Color.Transparent,
            focusedBorderColor = Color.Transparent
        )
    )
}

@Composable
fun TabSwitcher(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .height(45.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(LightBlueBg)
            .padding(4.dp)
    ) {
        val tabs = listOf(stringResource(R.string.tab_matches), stringResource(R.string.tab_playgrounds))
        tabs.forEachIndexed { index, title ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selectedTab == index) Color.White else Color.Transparent)
                    .clickable { onTabSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedTab == index) Color.Black else Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun SubFilterChips(selected: String, onSelect: (String) -> Unit) {
    val labels = listOf("All") // Simplified

    LazyRow(
        modifier = Modifier.padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(labels) { label ->
            val isSelected = label == selected
            Surface(
                shape = CircleShape,
                color = if (isSelected) BrandBlue else Color.White,
                border = BorderStroke(1.dp, if (isSelected) BrandBlue else BrandBlue.copy(alpha = 0.5f)),
                modifier = Modifier.clickable { onSelect(label) }
            ) {
                Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = if (isSelected) Color.White else BrandBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}


@Composable
fun InfoRow(icon: ImageVector, text: String, tint: Color = Color.Gray) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(" $text", color = tint, fontSize = 12.sp)
    }
}

// --- Empty State & Error ---

@Composable
fun EmptyStateView(message: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color.Black
        )
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            textAlign = TextAlign.Center,
            color = Color.Red,
            modifier = Modifier.padding(16.dp)
        )
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@Composable
fun BottomSheetDragHandle() {
    Box(Modifier.padding(vertical = 12.dp).width(40.dp).height(4.dp).clip(CircleShape).background(Color.LightGray))
}
