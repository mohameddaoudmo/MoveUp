package com.moveup.semicolonltd.presentation.playground_details

import androidx.compose.foundation.background
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.moveup.semicolonltd.domain.model.Playground
import com.moveup.semicolonltd.presentation.playground_details.components.*
import com.moveup.semicolonltd.presentation.common.MediaGallerySection
import com.moveup.semicolonltd.presentation.common.FullScreenMediaViewer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaygroundDetailsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMatchDetails: (String) -> Unit = {},
    onNavigateToMap: (String, String, String) -> Unit = { _, _, _ -> },
    playgroundId: String,
    viewModel: PlaygroundDetailsViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    
    LaunchedEffect(playgroundId) {
        viewModel.init(playgroundId)
    }
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(Res.string.tab_info),
        stringResource(Res.string.tab_upcoming),
        stringResource(Res.string.tab_reviews)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.title_playground_details), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(Res.string.action_back)) }
                },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Default.Send, null) }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (val currentState = state) {
                is PlaygroundDetailsState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is PlaygroundDetailsState.Error -> {
                    Text(text = currentState.message, color = Color.Red, modifier = Modifier.align(Alignment.Center))
                }
                is PlaygroundDetailsState.Success -> {
                    val playground = currentState.playground
                    val playgroundMedia = if (playground.media.isNotEmpty()) {
                        playground.media
                    } else {
                        playground.images.mapIndexed { index, url ->
                            com.moveup.semicolonltd.domain.model.Media(
                                id = index,
                                url = url,
                                type = "image",
                                collection = "images"
                            )
                        }
                    }
                    
                    var selectedMedia by remember { mutableStateOf(playgroundMedia.firstOrNull()) }
                    var selectedMediaIndex by remember { mutableIntStateOf(0) }
                    var showFullScreenGallery by remember { mutableStateOf(false) }

                    LaunchedEffect(playground.media) {
                         if (selectedMedia == null && playgroundMedia.isNotEmpty()) {
                            selectedMedia = playgroundMedia.first()
                        }
                    }

                    if (showFullScreenGallery) {
                         FullScreenMediaViewer(
                            mediaList = playgroundMedia,
                            initialIndex = selectedMediaIndex,
                            onDismiss = { showFullScreenGallery = false }
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF6F6F6))
                            .verticalScroll(rememberScrollState())
                    ) {
                        // 1. Media Section
                        MediaGallerySection(
                            media = selectedMedia,
                            itemId = playground.id.toString(),
                            allMedia = playgroundMedia,
                            onMediaClick = {
                                showFullScreenGallery = true
                            },
                            onThumbnailClick = { index, newMedia ->
                                selectedMediaIndex = index
                                selectedMedia = newMedia
                            }
                        )

                        // 2. Title Section
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                playground.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = PrimaryBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocationOn, null, tint = StarYellow, modifier = Modifier.size(18.dp))
                                Text(" ${playground.city}, ${playground.address}", color = Color.Gray, fontSize = 14.sp)
                            }
                        }

                        // 3. Tabs
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor =Color(0xff),
                            contentColor = PrimaryBlue,
                            divider = { Divider(color = Color(0xFFF1F1F1)) }
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = {
                                        Text(
                                            title,
                                            fontSize = 16.sp,
                                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                )
                            }
                        }

                        // 4. Tab Content
                        Box(modifier = Modifier.padding(16.dp)) {
                            when (selectedTab) {
                                0 -> InfoTabContent(
                                    playground = playground,
                                    onMapFullScreenClick = { lat, lng, title ->
                                        onNavigateToMap(lat.toString(), lng.toString(), title)
                                    }
                                )
                                1 -> UpcomingTabContent(
                                    upcomingMatches = currentState.upcomingMatches,
                                    onPageChange = { page ->
                                        viewModel.loadUpcomingMatches(playground.id.toString(), page)
                                    },
                                    onMatchClick = onNavigateToMatchDetails
                                )
                                2 -> ReviewsTabContent(
                                    reviews = currentState.reviews,
                                    onPageChange = { page ->
                                        viewModel.loadReviews(playground.id.toString(), page)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

