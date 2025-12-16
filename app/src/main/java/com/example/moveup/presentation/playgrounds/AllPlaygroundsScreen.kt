package com.example.moveup.presentation.playgrounds

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.moveup.domain.model.Playground
import com.example.moveup.presentation.home.UiState
import com.example.moveup.presentation.home.PrimaryBlue
import com.example.moveup.presentation.home.TextBlack
import com.example.moveup.presentation.home.TextGray
import com.example.moveup.presentation.home.BackgroundWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllPlaygroundsScreen(
    viewModel: AllPlaygroundsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {}
) {
    val playgroundsState by viewModel.playgroundsState.collectAsState()
    val listState = rememberLazyListState()

    // Load playgrounds when screen is first composed
    LaunchedEffect(Unit) {
        viewModel.loadPlaygrounds()
    }

    // Detect when user scrolls to bottom for pagination
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index
                val totalItems = layoutInfo.totalItemsCount
                
                if (lastVisibleItemIndex != null && lastVisibleItemIndex >= totalItems - 2) {
                    // Near the end, load next page
                    if (playgroundsState is UiState.Success) {
                        viewModel.loadNextPage()
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "All Playgrounds",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = TextBlack
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundWhite
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(BackgroundWhite)
        ) {
            when (val state = playgroundsState) {
                is UiState.Loading -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(6) {
                            com.example.moveup.presentation.common.PlaygroundCardShimmer()
                        }
                    }
                }
                is UiState.Success -> {
                    val playgrounds = state.data.playgrounds
                    if (playgrounds.isEmpty()) {
                        Text(
                            text = "No playgrounds found",
                            modifier = Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextGray
                        )
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(playgrounds) { playground ->
                                PlaygroundCardItem(
                                    playground = playground,
                                    onClick = { /* TODO: Navigate to playground details */ }
                                )
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Red
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.loadPlaygrounds() },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Text("Retry")
                        }
                    }
                }
                else -> {
                    // Idle state
                }
            }
        }
    }
}

@Composable
fun PlaygroundCardItem(
    playground: Playground,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(12.dp)
        ) {
            // Playground Image
            AsyncImage(
                model = playground.image,
                contentDescription = playground.name,
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.LightGray, RoundedCornerShape(8.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Playground Info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = playground.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${playground.city} • ${playground.grassType}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = playground.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGray,
                    maxLines = 2
                )

                playground.distance?.let { distance ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "%.1f km away".format(distance / 1000),
                        style = MaterialTheme.typography.bodySmall,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
