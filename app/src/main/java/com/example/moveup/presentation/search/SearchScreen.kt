package com.example.moveup.presentation.search

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportsAppSearchScreen(
    initialTab: Int = 0,
    onHomeClick: () -> Unit,
    onSportsClick: () -> Unit,
    onWalletClick: () -> Unit,
    onProfileClick: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) } // 0: Matches, 1: Playgrounds
    var showFilterSheet by remember { mutableStateOf(false) }
    
    val matchesState by viewModel.matchesState.collectAsState()
    val playgroundsState by viewModel.playgroundsState.collectAsState()
    val matchFilters by viewModel.matchFilters.collectAsState()
    val playgroundFilters by viewModel.playgroundFilters.collectAsState()

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        modifier = Modifier.systemBarsPadding()  .background(BackgroundWhite),
        topBar = { SearchTopBar(onFilterClick = { showFilterSheet = true }) },
        bottomBar = { 
            HomeBottomNavigation(
                currentRoute = "search",
                onHomeClick = onHomeClick,
                onSearchClick = {}, // Already on search
                onSportsClick = onSportsClick,
                onWalletClick = onWalletClick,
                onProfileClick = onProfileClick
            ) 
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(BackgroundWhite)
        ) {
            // 1. Search Bar
            Column(modifier = Modifier.padding(horizontal = 6.dp)) {
                SearchBarSection()
            }
            // 2. Main Tab Switcher (Matches/Playgrounds)
            TabSwitcher(selectedTab) { selectedTab = it }

            // 3. Sub-Filters (All, Public, Private)
            if (selectedTab == 0) {
                 SubFilterChips(
                     selected = if(matchFilters.sortBy == "date") "Date" else "All", // Simplified for demo
                     onSelect = { /* TODO: Implement quick filters */}
                 )
            } else {
                 SubFilterChips(selected = "All", onSelect = {})
            }
Spacer(Modifier.height(12.dp))
            // 4. Content Area
            if (selectedTab == 0) {
                MatchesContent(
                    matchesState = matchesState,
                    onLoadNextPage = { viewModel.loadNextMatchPage() },
                    onRetry = { viewModel.loadMatches() }
                )
            } else {
                PlaygroundsContent(
                    playgroundsState = playgroundsState,
                    onLoadNextPage = { viewModel.loadNextPlaygroundPage() },
                    onRetry = { viewModel.loadPlaygrounds() }
                )
            }
        }

        // Bottom Sheet Logic
        if (showFilterSheet) {
            ModalBottomSheet(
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


// --- Content Sections ---

@Composable
fun MatchesContent(
    matchesState: UiState<com.example.moveup.domain.model.PaginatedMatches>,
    onLoadNextPage: () -> Unit,
    onRetry: () -> Unit
) {
    val listState = rememberLazyListState()

    // Pagination detection
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index
                val totalItems = layoutInfo.totalItemsCount
                if (lastVisibleItemIndex != null && lastVisibleItemIndex >= totalItems - 2) {
                    if (matchesState is UiState.Success) {
                        onLoadNextPage()
                    }
                }
            }
    }

    when (matchesState) {
        is UiState.Loading -> {
             LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(5) {
                    com.example.moveup.presentation.common.GameCardShimmer()
                }
            }
        }
        is UiState.Success -> {
            val matches = matchesState.data.matches
             if (matches.isEmpty()) {
                EmptyStateView("No matches found")
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(matches) { match ->
                        GameCardItem(
                            gameId = match.id.toString(),
                            title = match.playground.name,
                            hostName = "${match.organizer.firstName} ${match.organizer.lastName}",
                            distance = match.distance?.let { String.format("%.1f Km", it / 1000) } ?: "N/A",
                            players = "${match.playersCount}/${match.playersPerSide * 2}",
                            price = "$${match.price}",
                            imageUrl = match.playground.image,
                            onClaimSpot = { /* Navigate to details */ }
                        )
                    }
                     item {
                        if (matchesState.data.pagination.currentPage < matchesState.data.pagination.lastPage) {
                           Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                               CircularProgressIndicator(color = BrandBlue, modifier = Modifier.size(24.dp))
                           }
                        }
                    }
                }
            }
        }
        is UiState.Error -> {
            ErrorView(message = matchesState.message, onRetry = onRetry)
        }
        else -> {}
    }
}


@Composable
fun PlaygroundsContent(
    playgroundsState: UiState<com.example.moveup.domain.model.PaginatedPlaygrounds>,
    onLoadNextPage: () -> Unit,
    onRetry: () -> Unit
) {
     val listState = rememberLazyListState()

    // Pagination detection
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index
                val totalItems = layoutInfo.totalItemsCount
                if (lastVisibleItemIndex != null && lastVisibleItemIndex >= totalItems - 2) {
                    if (playgroundsState is UiState.Success) {
                        onLoadNextPage()
                    }
                }
            }
    }

    when (playgroundsState) {
        is UiState.Loading -> {
             LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(5) {
                    com.example.moveup.presentation.common.PlaygroundCardShimmer()
                }
            }
        }
        is UiState.Success -> {
            val playgrounds = playgroundsState.data.playgrounds
             if (playgrounds.isEmpty()) {
                EmptyStateView("No playgrounds found")
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(playgrounds) { playground ->
                        PlaygroundCardItem(
                            playground = playground,
                            onClick = { /* Navigate to details */ }
                        )
                    }
                     item {
                        if (playgroundsState.data.pagination.currentPage < playgroundsState.data.pagination.lastPage) {
                           Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                               CircularProgressIndicator(color = BrandBlue, modifier = Modifier.size(24.dp))
                           }
                        }
                    }
                }
            }
        }
        is UiState.Error -> {
             ErrorView(message = playgroundsState.message, onRetry = onRetry)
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
            .padding(16.dp),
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
            .padding(horizontal = 6.dp),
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
    val labels = listOf("All", "Public", "Private") // Simplified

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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MatchFilterContent(
    currentFilters: MatchFilters,
    onApply: (MatchFilters) -> Unit,
    onReset: () -> Unit
) {
    var sortBy by remember { mutableStateOf(currentFilters.sortBy ?: "") }
    var sortOrder by remember { mutableStateOf(currentFilters.sortOrder ?: "") }
    var playersPerSide by remember { mutableStateOf(currentFilters.playersPerSide?.toString() ?: "") }
    var priceValue by remember { mutableFloatStateOf(currentFilters.price?.toFloatOrNull() ?: 0f) }
    
    var sortByExpanded by remember { mutableStateOf(false) }
    var sortOrderExpanded by remember { mutableStateOf(false) }
    var playersExpanded by remember { mutableStateOf(false) }

    val sortByOptions = listOf("date", "price", "distance", "players_count")
    val sortOrderOptions = listOf("asc", "desc")
    val playersPerSideOptions = listOf("5", "6", "7", "8", "9", "10", "11")

    Column(Modifier.padding(24.dp).fillMaxWidth().verticalScroll(rememberScrollState())) {
        Text("Filters Matches", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkText, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        
        // Sort By
        ExposedDropdownMenuBox(expanded = sortByExpanded, onExpandedChange = { sortByExpanded = it }) {
             OutlinedTextField(
                value = sortBy, onValueChange = {}, readOnly = true, label = { Text("Sort By") },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, "") },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = sortByExpanded, onDismissRequest = { sortByExpanded = false }) {
                sortByOptions.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { sortBy = option; sortByExpanded = false })
                }
            }
        }
        Spacer(Modifier.height(16.dp))

         // Sort Order
        ExposedDropdownMenuBox(expanded = sortOrderExpanded, onExpandedChange = { sortOrderExpanded = it }) {
             OutlinedTextField(
                value = sortOrder, onValueChange = {}, readOnly = true, label = { Text("Sort Order") },
                trailingIcon = { Icon(Icons.Default.ArrowDropDown, "") },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
             ExposedDropdownMenu(expanded = sortOrderExpanded, onDismissRequest = { sortOrderExpanded = false }) {
                sortOrderOptions.forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { sortOrder = option; sortOrderExpanded = false })
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // Players
        FilterLabel("Player per side")
        FlowRow(maxItemsInEachRow = 4, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            playersPerSideOptions.forEach { option ->
                val isSelected = option == playersPerSide
                FilterChip(
                    selected = isSelected,
                    onClick = { playersPerSide = if (isSelected) "" else option },
                    label = { Text(option) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrandBlue, selectedLabelColor = Color.White)
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        FilterLabel("Max Price: $${String.format("%.2f", priceValue)}")
        Slider(
            value = priceValue,
            onValueChange = { priceValue = it },
            valueRange = 0f..500f,
            thumb = {
                Surface(
                    modifier = Modifier.size(26.dp),
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(4.dp, BrandBlue),
                    shadowElevation = 4.dp
                ) {}
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    sliderState = sliderState,
                    modifier = Modifier.height(8.dp),
                    colors = SliderDefaults.colors(
                        activeTrackColor = BrandBlue,
                        inactiveTrackColor = Color(0xFFD1E8FF)
                    )
                )
            }
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
             TextButton(onClick = {
                 sortBy = ""
                 sortOrder = ""
                 playersPerSide = ""
                 priceValue = 0f
                 onReset()
             }) { Text("Reset") }
             
             Button(onClick = {
                 onApply(MatchFilters(
                     sortBy = sortBy.ifBlank { null },
                     sortOrder = sortOrder.ifBlank { null },
                     playersPerSide = playersPerSide.toIntOrNull(),
                     price = if (priceValue > 0) priceValue.toString() else null
                 ))
             }, colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)) {
                Text("Apply Filters", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaygroundFilterContent(
    currentFilters: PlaygroundFilters,
    onApply: (PlaygroundFilters) -> Unit,
    onReset: () -> Unit
) {
    val scrollState = rememberScrollState()
    
    var name by remember { mutableStateOf(currentFilters.query ?: "") }
    var address by remember { mutableStateOf(currentFilters.address ?: "") }
    var city by remember { mutableStateOf(currentFilters.city ?: "") }
    var grassType by remember { mutableStateOf("") }
    var accessibilitySelected by remember { 
        mutableStateOf(currentFilters.accessibility ?: "Public access") 
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 1. Header ---
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Filters Playgrounds",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF003366), // DarkNavy
            modifier = Modifier.padding(vertical = 16.dp)
        )

        // --- 2. Playground Name ---
        PlaygroundFilterLabel("Playground Name")
        PlaygroundFilterTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = "Enter playground name"
        )

        // --- 3. Address ---
        PlaygroundFilterLabel("Address")
        PlaygroundFilterTextField(
            value = address,
            onValueChange = { address = it },
            placeholder = "Enter full address"
        )

        // --- 4. City (Dropdown style) ---
        PlaygroundFilterLabel("City")
        PlaygroundFilterDropdownField(
            value = city,
            onValueChange = { city = it },
            placeholder = "Enter city"
        )

        // --- 5. Player per side (Chips) - REMOVED (Not supported by API) ---
/*        PlaygroundFilterLabel("Player per side")
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
           // ... removed ...
        } */

        // --- 6. Grass Type (Dropdown style) ---
        PlaygroundFilterLabel("Grass Type")
        PlaygroundFilterDropdownField(
            value = grassType,
            onValueChange = { grassType = it },
            placeholder = "Enter Grass Type"
        )

        // --- 7. Accessibility (Radio Buttons) ---
        PlaygroundFilterLabel("Accessibility (General)")
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Public Access
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.selectable(
                    selected = accessibilitySelected == "Public access",
                    onClick = { accessibilitySelected = "Public access" }
                )
            ) {
                RadioButton(
                    selected = (accessibilitySelected == "Public access"),
                    onClick = { accessibilitySelected = "Public access" },
                    colors = RadioButtonDefaults.colors(selectedColor = BrandBlue)
                )
                Text("Public Access", fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.width(32.dp))

            // Private
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.selectable(
                    selected = accessibilitySelected == "Private",
                    onClick = { accessibilitySelected = "Private" }
                )
            ) {
                RadioButton(
                    selected = (accessibilitySelected == "Private"),
                    onClick = { accessibilitySelected = "Private" },
                    colors = RadioButtonDefaults.colors(selectedColor = BrandBlue)
                )
                Text("Private", fontSize = 14.sp)
            }
        }

        // --- 8. Apply Filters Button ---
        Spacer(modifier = Modifier.height(40.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
             TextButton(onClick = {
                 name = ""
                 address = ""
                 city = ""
                 grassType = ""
                 accessibilitySelected = "Public access"
                 onReset()
             }) { Text("Reset") }
             
             Button(
                onClick = {
                    onApply(PlaygroundFilters(
                        query = name.ifBlank { null },
                        address = address.ifBlank { null },
                        city = city.ifBlank { null },
                        categoryId = null, // TODO: Map grassType to ID if needed
                        accessibility = accessibilitySelected
                    ))
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Apply Filters", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// --- Helper Components for Playground Filters ---

@Composable
fun PlaygroundFilterLabel(text: String) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 12.dp)
    )
}

@Composable
fun PlaygroundFilterTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.LightGray, fontSize = 14.sp) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color(0xFFE0E0E0), // LightBorder
            focusedBorderColor = BrandBlue
        )
    )
}

@Composable
fun PlaygroundFilterDropdownField(
    value: String,
    onValueChange: (String) -> Unit, // Placeholder for potential dropdown logic
    placeholder: String
) {
    // For now, simple text field acting as placeholder for dropdown behavior
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        // readOnly = true, // Temporarily editable to allow input
        placeholder = { Text(placeholder, color = Color.Black, fontSize = 14.sp) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        /* trailingIcon = {
             Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Black)
        }, */ // Remove icon if editable, or implement proper dropdown
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = Color(0xFFE0E0E0), // LightBorder
            focusedBorderColor = BrandBlue
        )
    )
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
