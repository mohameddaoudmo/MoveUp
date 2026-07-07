package com.moveup.semicolonltd.presentation.matches

import androidx.compose.foundation.background
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import com.moveup.semicolonltd.domain.repository.MatchFilters
import com.moveup.semicolonltd.presentation.home.GameCardItem
import com.moveup.semicolonltd.presentation.home.UiState
import org.jetbrains.compose.resources.stringResource
import com.moveup.semicolonltd.presentation.home.PrimaryBlue
import com.moveup.semicolonltd.presentation.home.TextBlack
import com.moveup.semicolonltd.presentation.home.TextGray
import com.moveup.semicolonltd.presentation.home.BackgroundWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllMatchesScreen(
    viewModel: AllMatchesViewModel = koinViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToMatchDetails: (String) -> Unit = {}
) {
    val matchesState by viewModel.matchesState.collectAsState()
    val listState = rememberLazyListState()
    var showFilterDialog by remember { mutableStateOf(false) }

    // Load matches when screen is first composed
    LaunchedEffect(Unit) {
        viewModel.loadMatches()
    }

    // Detect when user scrolls to bottom for pagination
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index
                val totalItems = layoutInfo.totalItemsCount
                
                if (lastVisibleItemIndex != null && lastVisibleItemIndex >= totalItems - 2) {
                    // Near the end, load next page
                    if (matchesState is UiState.Success) {
                        viewModel.loadNextPage()
                    }
                }
            }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    if (showFilterDialog) {
        ModalBottomSheet(
            onDismissRequest = { showFilterDialog = false },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            FilterBottomSheet(
                onDismiss = { showFilterDialog = false },
                onApplyFilters = { filters ->
                    viewModel.updateFilters(filters)
                    showFilterDialog = false
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.title_all_matches),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.action_back),
                            tint = TextBlack
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showFilterDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = stringResource(Res.string.action_filter),
                            tint = TextBlack
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundWhite
                )
            )
        },
        containerColor = BackgroundWhite
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (matchesState) {
                is UiState.Loading -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        items(5) {
                            com.moveup.semicolonltd.presentation.common.GameCardShimmer()
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
                is UiState.Success -> {
                    val paginatedMatches = (matchesState as UiState.Success).data
                    
                    if (paginatedMatches.matches.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(Res.string.msg_no_matches_found),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextGray
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.loadMatches() },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                                ) {
                                    Text(stringResource(Res.string.action_refresh))
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(vertical = 16.dp)
                        ) {
                            items(paginatedMatches.matches) { match ->
                                GameCardItem(
                                    gameId = match.id.toString(),
                                    title = match.playground.name,
                                    hostName = "${match.organizer.firstName} ${match.organizer.lastName}",
                                    distance = match.distance?.let { 
                                        val km = it / 1000.0
                                        val formattedKm = if (km % 1.0 == 0.0) km.toInt().toString() else (kotlin.math.round(km * 10) / 10.0).toString()
                                        "${formattedKm} Km"
                                    } ?: "N/A",
                                    players = "${match.playersCount}/${match.playersPerSide * 2}",
                                    price = "$${match.price}",
                                    imageUrl = match.playground.image,
                                    onClaimSpot = onNavigateToMatchDetails
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            
                            // Loading indicator at bottom when loading next page
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = PrimaryBlue
                                    )
                                }
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.msg_failed_load_matches),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextGray
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = (matchesState as UiState.Error).message,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextGray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.loadMatches() },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text(stringResource(Res.string.action_retry))
                            }
                        }
                    }
                }
                UiState.Idle -> {
                    // Initial state
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    onDismiss: () -> Unit,
    onApplyFilters: (MatchFilters) -> Unit
) {
    var sortBy by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf("") }
    var playersPerSide by remember { mutableStateOf("") }
    // Price Slider State
    var priceValue by remember { mutableFloatStateOf(0f) }
    
    var startTime by remember { mutableStateOf("") }
    var endTime by remember { mutableStateOf("") }

    var sortByExpanded by remember { mutableStateOf(false) }
    var sortOrderExpanded by remember { mutableStateOf(false) }
    var playersExpanded by remember { mutableStateOf(false) }

    val sortByOptions = listOf("date", "price", "distance", "players_count")
    val sortOrderOptions = listOf("asc", "desc")
    val playersPerSideOptions = listOf("5", "6", "7", "8", "9", "10", "11")

    val sortOrderLabels = mapOf("asc" to stringResource(Res.string.order_asc), "desc" to stringResource(Res.string.order_desc))
    val sortByLabels = mapOf(
        "date" to stringResource(Res.string.sort_date),
        "price" to stringResource(Res.string.sort_price),
        "distance" to stringResource(Res.string.sort_distance),
        "players_count" to stringResource(Res.string.sort_players_count)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.9f) // Take 90% of screen height
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(Res.string.title_filter_matches),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Sort By
        ExposedDropdownMenuBox(
            expanded = sortByExpanded,
            onExpandedChange = { sortByExpanded = it }
        ) {
            OutlinedTextField(
                value = sortByLabels[sortBy] ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(Res.string.label_sort_by)) },
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, "")
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = TextGray
                )
            )
            ExposedDropdownMenu(
                expanded = sortByExpanded,
                onDismissRequest = { sortByExpanded = false }
            ) {
                sortByOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(sortByLabels[option] ?: option.capitalize()) },
                        onClick = {
                            sortBy = option
                            sortByExpanded = false
                        }
                    )
                }
            }
        }

        // Sort Order
        ExposedDropdownMenuBox(
            expanded = sortOrderExpanded,
            onExpandedChange = { sortOrderExpanded = it }
        ) {
            OutlinedTextField(
                value = sortOrderLabels[sortOrder] ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(Res.string.label_sort_order)) },
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, "")
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = TextGray
                )
            )
            ExposedDropdownMenu(
                expanded = sortOrderExpanded,
                onDismissRequest = { sortOrderExpanded = false }
            ) {
                sortOrderOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(sortOrderLabels[option] ?: option.uppercase()) },
                        onClick = {
                            sortOrder = option
                            sortOrderExpanded = false
                        }
                    )
                }
            }
        }

        // Players Per Side
        ExposedDropdownMenuBox(
            expanded = playersExpanded,
            onExpandedChange = { playersExpanded = it }
        ) {
            OutlinedTextField(
                value = playersPerSide,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(Res.string.label_players_per_side)) },
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, "")
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = TextGray
                )
            )
            ExposedDropdownMenu(
                expanded = playersExpanded,
                onDismissRequest = { playersExpanded = false }
            ) {
                playersPerSideOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.format_players_vs, option, option)) },
                        onClick = {
                            playersPerSide = option
                            playersExpanded = false
                        }
                    )
                }
            }
        }

    // Price Slider
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(Res.string.label_max_price),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                val cents = kotlin.math.round(priceValue * 100).toInt()
                val dollars = cents / 100
                val c = cents % 100
                val formattedPrice = "$dollars.${c.toString().padStart(2, '0')}"
                Text(
                    text = "$$formattedPrice",
                    style = MaterialTheme.typography.bodyLarge,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold
                )
            }
            Slider(
                value = priceValue,
                onValueChange = { priceValue = it },
                valueRange = 0f..500f,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryBlue,
                    activeTrackColor = PrimaryBlue,
                    inactiveTrackColor = Color.LightGray
                )
            )
        }

        // Start Time
        OutlinedTextField(
            value = startTime,
            onValueChange = { startTime = it },
            label = { Text(stringResource(Res.string.label_start_time)) },
            placeholder = { Text("HH:MM:SS") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = TextGray
            )
        )

        // End Time
        OutlinedTextField(
            value = endTime,
            onValueChange = { endTime = it },
            label = { Text(stringResource(Res.string.label_end_time)) },
            placeholder = { Text("HH:MM:SS") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = TextGray
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = {
                    // Reset
                    sortBy = ""
                    sortOrder = ""
                    playersPerSide = ""
                    priceValue = 0f
                    startTime = ""
                    endTime = ""
                    onApplyFilters(MatchFilters())
                }
            ) {
                Text(stringResource(Res.string.action_reset), color = PrimaryBlue)
            }

            Button(
                onClick = {
                    val filters = MatchFilters(
                        sortBy = sortBy.ifBlank { null },
                        sortOrder = sortOrder.ifBlank { null },
                        playersPerSide = playersPerSide.toIntOrNull(),
                        price = if (priceValue > 0) priceValue.toString() else null,
                        startTime = startTime.ifBlank { null },
                        endTime = endTime.ifBlank { null }
                    )
                    onApplyFilters(filters)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier.width(150.dp)
            ) {
                Text(stringResource(Res.string.action_apply))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun String.capitalize() = replaceFirstChar {
    if (it.isLowerCase()) it.titlecase() else it.toString()
}

