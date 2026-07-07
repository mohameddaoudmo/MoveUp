package com.moveup.semicolonltd.presentation.playgrounds

import androidx.compose.foundation.background
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import coil3.request.ImageRequest
import com.moveup.semicolonltd.util.formatWith
import org.jetbrains.compose.resources.stringResource
import com.moveup.semicolonltd.domain.model.Playground
import com.moveup.semicolonltd.presentation.home.UiState
import com.moveup.semicolonltd.presentation.home.PrimaryBlue
import com.moveup.semicolonltd.presentation.home.TextBlack
import com.moveup.semicolonltd.presentation.home.TextGray
import com.moveup.semicolonltd.presentation.home.BackgroundWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllPlaygroundsScreen(
    viewModel: AllPlaygroundsViewModel = koinViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToPlaygroundDetails: (String) -> Unit = {}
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
                        text = stringResource(Res.string.title_all_playgrounds),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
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
                            com.moveup.semicolonltd.presentation.common.PlaygroundCardShimmer()
                        }
                    }
                }
                is UiState.Success -> {
                    val playgrounds = state.data.playgrounds
                    if (playgrounds.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.no_playgrounds_found),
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
                                    onClick = { onNavigateToPlaygroundDetails(playground.id.toString()) }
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
                            Text(stringResource(Res.string.action_retry))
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
    Box(
        modifier = Modifier
            .fillMaxWidth() // Changed from fixed width to fill width of the list item
            .height(280.dp) // Set a fixed height for the card look
            .padding(horizontal = 2.dp)
            .clickable(onClick = onClick)
            .clip(RoundedCornerShape(16.dp)) // Clip the entire card
    )
    {
        // Image Placeholder
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.DarkGray)
        ) {
            // Use media array if available, fallback to image field
            val firstMedia = playground.media.firstOrNull()
            if (firstMedia != null) {
                com.moveup.semicolonltd.presentation.common.MediaDisplay(
                    media = firstMedia,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    enableZoom = false
                )
            } else {
                // Fallback to old image field for backward compatibility
                val imageUrl = if (playground.image == "http://move-up.gostcode.com/public/placeholders/user.png") null else playground.image
                com.moveup.semicolonltd.presentation.common.MediaDisplayFromUrl(
                    url = imageUrl,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                            startY = 300f
                        )
                    )
            )
        }

        // Rating Badge
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 16.dp)
        ) {
            Text(
                text = stringResource(Res.string.label_playground_rating), // Mock rating
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Bottom Content
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 24.dp)
        ) {
            Text(
                text = playground.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            
            val distanceText = playground.distance?.let { 
                val km = it / 1000.0
                val formattedKm = if (km % 1.0 == 0.0) km.toInt().toString() else (kotlin.math.round(km * 10) / 10.0).toString()
                stringResource(Res.string.format_distance_km).formatWith(formattedKm)
            } ?: stringResource(Res.string.label_distance_na)
            Text(
                text = "?? $distanceText",
                color = Color.LightGray,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFDC846)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Text(playground.grassType, color = Color.Black, fontSize = 12.sp)
            }
        }
    }
}

