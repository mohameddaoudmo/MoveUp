package com.example.moveup.presentation.search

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
    onHomeClick: () -> Unit,
    onSportsClick: () -> Unit,
    onWalletClick: () -> Unit,
    onProfileClick: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(if (initialTab == "playgrounds") 1 else 0) }
    var showFilterSheet by remember { mutableStateOf(false) }
    
    val matchesState by viewModel.matchesState.collectAsState()
    val playgroundsState by viewModel.playgroundsState.collectAsState()
    val matchFilters by viewModel.matchFilters.collectAsState()
    val playgroundFilters by viewModel.playgroundFilters.collectAsState()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    
    // Track search bar visibility based on scroll direction
    var isSearchVisible by remember { mutableStateOf(true) }
    
    LaunchedEffect(listState) {
        var previousIndex = listState.firstVisibleItemIndex
        var previousOffset = listState.firstVisibleItemScrollOffset
        
        snapshotFlow { 
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset 
        }.collect { (currentIndex, currentOffset) ->
            // Determine scroll direction
            val isScrollingUp = when {
                currentIndex < previousIndex -> true
                currentIndex > previousIndex -> false
                else -> currentOffset < previousOffset
            }
            
            // Show search bar when scrolling up or at the very top
            isSearchVisible = isScrollingUp || (currentIndex == 0 && currentOffset == 0)
            
            previousIndex = currentIndex
            previousOffset = currentOffset
        }
    }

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

    Scaffold(
        modifier = Modifier.systemBarsPadding().background(BackgroundWhite),
        topBar = { SearchTopBar(onFilterClick = { showFilterSheet = true }) },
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
            // LazyColumn with content only
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    // Dynamic padding: only add space when search/tabs/title are visible
                    top = if (isSearchVisible) 180.dp else 0.dp,
                    bottom = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Spacer for visual breathing room
                item {
                    Spacer(Modifier.height(16.dp))
                }

                // Content Items (Based on selected tab)
                if (selectedTab == 0) {
                    matchesListItems(
                        matchesState = matchesState,
                        onRetry = { viewModel.loadMatches() },
                        onClaimSpot = { /* Navigate to details */ }
                    )
                } else {
                    playgroundsListItems(
                        playgroundsState = playgroundsState,
                        onRetry = { viewModel.loadPlaygrounds() },
                        onPlaygroundClick = { /* Navigate to details */ }
                    )
                }
            }
            
            // Overlaid Search, Title, and Tabs with AnimatedVisibility
            AnimatedVisibility(
                visible = isSearchVisible,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BackgroundWhite)
                ) {
                    SearchBarSection()
                    
                    // Section Title
                    Text(
                        text = if (selectedTab == 0) "Matches" else "Playgrounds",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    
                    // TabSwitcher
                    TabSwitcher(selectedTab) { selectedTab = it }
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
                     MatchFilterContent(
                         currentFilters = matchFilters,
                         onApply = { filters ->
                             viewModel.updateMatchFilters(filters)
                             showFilterSheet = false
                         },
                         onReset = {
                             viewModel.updateMatchFilters(MatchFilters())
                         }
                     )
                } else {
                    PlaygroundFilterContent(
                        currentFilters = playgroundFilters,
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
                item { EmptyStateView("No matches found") }
            } else {
                items(matches) { match ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        GameCardItem(
                            gameId = match.id.toString(),
                            title = match.playground.name,
                            hostName = "${match.organizer.firstName} ${match.organizer.lastName}",
                            distance = match.distance?.let { String.format("%.1f Km", it / 1000) } ?: "N/A",
                            players = "${match.playersCount}/${match.playersPerSide * 2}",
                            price = "$${match.price}",
                            imageUrl = match.playground.image,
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
                item { EmptyStateView("No playgrounds found") }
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
fun SearchTopBar(onFilterClick: () -> Unit) {
    Row(
        modifier = Modifier.background(BackgroundWhite)
            .fillMaxWidth()
            .padding(top =16.dp, start = 16.dp , bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
         Spacer(modifier = Modifier.size(24.dp)) // Placeholder for centering title if needed
        Text("Search", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkText)
        IconButton(onClick = onFilterClick) {
            Icon(Icons.Default.Tune, contentDescription = null, tint = BrandGold)
        }
    }
}

@Composable
fun SearchBarSection() {
    OutlinedTextField(
        value = "",
        onValueChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        placeholder = { Text("Search matches or playgrounds", color = Color.Gray, fontSize = 14.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
        trailingIcon = { Icon(Icons.Default.Close, contentDescription = null, tint = Color.Black) },
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        maxLines = 1,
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
            .padding(16.dp)
            .fillMaxWidth()
            .height(45.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(LightBlueBg)
            .padding(4.dp)
    ) {
        val tabs = listOf("Matches", "Playgrounds")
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

// --- Bottom Sheet Contents ---



// --- Reusable UI Components ---

@Composable
fun FilterSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerSideChips(selectedOption: String, onOptionSelected: (String) -> Unit) {
    val options = listOf("5 a side", "6 a side", "7 a side", "8 a side", "9 a side", "10 a side", "11 a side", "12 a side")
    
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selectedOption
            Surface(
                onClick = { onOptionSelected(option) },
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) Color(0xFF007AFF) else Color.White,
                border = BorderStroke(1.dp, if (isSelected) Color(0xFF007AFF) else Color(0xFF007AFF).copy(alpha = 0.5f)),
                modifier = Modifier.height(36.dp)
            ) {
                Text(
                    text = option,
                    color = if (isSelected) Color.White else Color(0xFF007AFF),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun FilterDropdownField(
    label: String, 
    placeholder: String, 
    value: String = "",
    onValueChange: (String) -> Unit = {},
    icon: ImageVector? = null
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        if (label.isNotEmpty()) Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedCard(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color.LightGray),
            colors = CardDefaults.outlinedCardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null) Icon(icon, null, tint = Color(0xFF007AFF), modifier = Modifier.size(20.dp).padding(end = 8.dp))
                    if (value.isNotEmpty()) {
                        Text(value, color = Color.Black, fontSize = 14.sp)
                    } else {
                        Text(placeholder, color = Color.Gray, fontSize = 14.sp)
                    }
                }
                Icon(Icons.Default.KeyboardArrowDown, null, tint = Color.DarkGray)
            }
        }
    }
}


@Composable
fun MatchFilterContent(
    currentFilters: MatchFilters,
    onApply: (MatchFilters) -> Unit,
    onReset: () -> Unit
) {
    // State mapping
    var playerSide by remember { 
        mutableStateOf(currentFilters.playersPerSide?.let { "$it a side" } ?: "5 a side") 
    }
    // API uses single price string, UI wants Range. fallback to 0..100 if null or unparseable
    var priceRange by remember { 
        val maxPrice = currentFilters.price?.toFloatOrNull() ?: 100f
        mutableStateOf(0f..maxPrice) 
    }
    
    // Additional fields (mapping to potentially supported API params)
    var startTime by remember { mutableStateOf(currentFilters.startTime ?: "") }
    var endTime by remember { mutableStateOf(currentFilters.endTime ?: "") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Handle/Title
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("Filters Matches", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
        }

        FilterSectionTitle("Match Time")
        
        // Using FilterDropdownField as placeholders for Date/Time pickers for now
        FilterDropdownField("Start Date", "Show matches starting after this time", value = startTime, icon = Icons.Default.CalendarToday)
        FilterDropdownField("End Date", "Show matches ending before this time", value = endTime, icon = Icons.Default.CalendarToday)

        FilterSectionTitle("Player per side")
        PlayerSideChips(playerSide) { playerSide = it }

        FilterSectionTitle("City & Region")
        // City not supported by Match API yet, keeping UI as requested
        FilterDropdownField("", "Enter city & Region")

        FilterSectionTitle("Price Range")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$${priceRange.start.toInt()}", color = Color.Gray)
            Text("$${priceRange.endInclusive.toInt()}", color = Color.Gray)
        }
        RangeSlider(
            value = priceRange,
            onValueChange = { priceRange = it },
            valueRange = 0f..500f,
            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color(0xFF007AFF))
        )

        Button(
            onClick = {
                val playersCount = playerSide.substringBefore(" ").toIntOrNull()
                onApply(MatchFilters(
                    playersPerSide = playersCount,
                    price = priceRange.endInclusive.toInt().toString(),
                    startTime = startTime.ifBlank { null },
                    endTime = endTime.ifBlank { null }
                    // Preserving sort options is tricky if UI doesn't show them, 
                    // but usually filter sheet applies NEW filters. 
                    // Current design doesn't have sort, so we reset or ignore sort?
                    // We'll keep default sort or null.
                ))
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp).height(50.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
        ) {
            Text("Apply Filters", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PlaygroundFilterContent(
    currentFilters: PlaygroundFilters,
    onApply: (PlaygroundFilters) -> Unit,
    onReset: () -> Unit
) {
    var playerSide by remember { mutableStateOf("5 a side") } // Not supported by API
    var accessPublic by remember { mutableStateOf(currentFilters.accessibility == "Public access" || currentFilters.accessibility == null) }
    
    var name by remember { mutableStateOf(currentFilters.query ?: "") }
    var address by remember { mutableStateOf(currentFilters.address ?: "") }
    var city by remember { mutableStateOf(currentFilters.city ?: "") }
    var grassType by remember { mutableStateOf("") } // Maps to Category?

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text("Filters Playgrounds", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF003366))
        }

        FilterSectionTitle("Playground Name")
        OutlinedTextField(
            value = name, 
            onValueChange = { name = it }, 
            placeholder = { Text("Enter playground name") },
            modifier = Modifier.fillMaxWidth(), 
            shape = RoundedCornerShape(12.dp),
             colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color.LightGray,
                focusedBorderColor = Color(0xFF007AFF)
            )
        )

        FilterSectionTitle("Address")
        OutlinedTextField(
            value = address, 
            onValueChange = { address = it }, 
            placeholder = { Text("Enter full address") },
            modifier = Modifier.fillMaxWidth(), 
            shape = RoundedCornerShape(12.dp),
             colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color.LightGray,
                focusedBorderColor = Color(0xFF007AFF)
            )
        )

        FilterSectionTitle("City")
        // Mocking dropdown with text field behavior via custom component if needed, 
        // or just reusing the generic one but we need input.
        // User's FilterDropdownField is read-only-ish. 
        // I'll make a specialized one or use OutlinedTextField for input where appropriate.
        OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            placeholder = { Text("Enter city") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = Color.LightGray,
                focusedBorderColor = Color(0xFF007AFF)
            )
        )

        FilterSectionTitle("Player per side")
        PlayerSideChips(playerSide) { playerSide = it }

        FilterSectionTitle("Grass Type")
        FilterDropdownField("", "Enter Grass Type", value = grassType, onValueChange = { grassType = it })

        FilterSectionTitle("Accessibility (General)")
        Row(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                RadioButton(
                    selected = accessPublic, 
                    onClick = { accessPublic = true },
                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF007AFF))
                )
                Text("Public Access", fontSize = 14.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                RadioButton(
                    selected = !accessPublic, 
                    onClick = { accessPublic = false },
                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF007AFF))
                )
                Text("Private", fontSize = 14.sp)
            }
        }

        Button(
            onClick = {
                onApply(PlaygroundFilters(
                    query = name.ifBlank { null },
                    address = address.ifBlank { null },
                    city = city.ifBlank { null },
                    accessibility = if (accessPublic) "Public access" else "Private"
                    // grassType maps to categoryId? 
                    // playerSide ignored
                ))
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp).height(50.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF007AFF))
        ) {
            Text("Apply Filters", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PlaygroundFilterSelectionChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50.dp),
        color = if (isSelected) BrandBlue else Color.White,
        border = if (isSelected) null else BorderStroke(1.dp, BrandBlue)
    ) {
        Text(
            text = text,
            color = if (isSelected) Color.White else BrandBlue,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun FilterLabel(text: String) {
    Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Black, modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
fun BottomSheetDragHandle() {
    Box(Modifier.padding(vertical = 12.dp).width(40.dp).height(4.dp).clip(CircleShape).background(Color.LightGray))
}
