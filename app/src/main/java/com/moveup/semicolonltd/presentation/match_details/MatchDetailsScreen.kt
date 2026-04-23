package com.moveup.semicolonltd.presentation.match_details

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.domain.model.Match
import java.text.SimpleDateFormat
import java.util.Locale

// --- Colors ---
val BluePrimary = Color(0xFF007AFF)
val TextBlack = Color(0xFF1D1D1D)
val TextGray = Color(0xFF888888)
val SurfaceBg = Color(0xFFF9F9F9)
val YellowAccent = Color(0xFFFFD700)
val LightBlueBg = Color(0xFFEAF4FF)
val DangerRed = Color(0xFFD32F2F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailsScreen(
    gameId: String,
    isGuest: Boolean = false,
    viewModel: MatchDetailsViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onJoinMatchClick: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onNavigateToSignUp: () -> Unit = {},
    onNavigateToPlayground: (String) -> Unit = {},

    onNavigateToWallet: () -> Unit = {},
    onNavigateToReviews: (String, String) -> Unit = { _, _ -> },
    onNavigateToLineup: (String) -> Unit = {},
    onNavigateToPlayerProfile: (Int, String, String?) -> Unit = { _, _, _ -> }
) {
    val matchDetailsState by viewModel.matchDetailsState.collectAsState()
    var showLoginDialog by remember { mutableStateOf(false) }
    var showInsufficientFundsDialog by remember { mutableStateOf(false) }
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    // Load match details when screen opens
    LaunchedEffect(gameId) {
        viewModel.loadMatchDetails(gameId)
    }

    androidx.compose.runtime.DisposableEffect(gameId) {
        val topic = "match_$gameId"
        com.google.firebase.messaging.FirebaseMessaging.getInstance().subscribeToTopic(topic)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    android.util.Log.d("MatchDetails", "Subscribed to topic: $topic")
                }
            }
        onDispose {
            com.google.firebase.messaging.FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        android.util.Log.d("MatchDetails", "Unsubscribed from topic: $topic")
                    }
                }
        }
    }

    Scaffold(
        topBar = {
            MatchTopBar(
                onBack = onBackClick,
                onShare = {
                     // Share logic placeholder
                }
            )
        },
        bottomBar = {
            if (matchDetailsState is MatchDetailsUiState.Success) {
                val match = (matchDetailsState as MatchDetailsUiState.Success).match
                val isMatchEnded = match.status.lowercase() in listOf("finished", "completed", "played", "done")
                val isCancelled = match.status.lowercase() in listOf("cancelled", "canceled")
                
                if (selectedTabIndex == 1) { // Chat
                    ChatBottomBar(
                        uiState = matchDetailsState as MatchDetailsUiState.Success,
                        onCommentChange = viewModel::updateCommentText,
                        onSubmitComment = viewModel::submitComment
                    )
                } else if (!isMatchEnded && !isCancelled) {
                    // Logic: Show "Join Match" only on Info/Reviews tab
                     BottomJoinButton(
                         price = "${match.currency} ${match.price}",
                         onJoinClick = {
                            if (isGuest) {
                                showLoginDialog = true
                            } else {
                                onJoinMatchClick()
                            }
                         }
                     )
                }
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        
        if (showLoginDialog) {
            com.moveup.semicolonltd.presentation.common.LoginDialog(
                onDismiss = { showLoginDialog = false },
                onLoginClick = {
                    showLoginDialog = false
                    onNavigateToLogin()
                },
                onSignUpClick = {
                    showLoginDialog = false
                    onNavigateToSignUp()
                }
            )
        }

        if (showInsufficientFundsDialog) {
             androidx.compose.material3.AlertDialog(
                onDismissRequest = { 
                    showInsufficientFundsDialog = false 
                    onNavigateToWallet()
                },
                title = { Text(stringResource(R.string.title_insufficient_funds), fontWeight = FontWeight.Bold) },
                text = { Text(stringResource(R.string.msg_insufficient_funds)) },
                confirmButton = {
                    androidx.compose.material3.TextButton(
                        onClick = {
                            showInsufficientFundsDialog = false
                            onNavigateToWallet()
                        }
                    ) {
                        Text(stringResource(R.string.action_charge_wallet), color = BluePrimary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(
                        onClick = { 
                            showInsufficientFundsDialog = false 
                            onNavigateToWallet()
                        }
                    ) {
                        Text(stringResource(R.string.action_cancel), color = TextGray)
                    }
                },
                containerColor = Color.White
            )
        }

        when (val state = matchDetailsState) {
            is MatchDetailsUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BluePrimary)
                }
            }
            is MatchDetailsUiState.Success -> {
                MatchDetailsContentNew(
                    match = state.match,
                    uiState = state,
                    viewModel = viewModel,
                    paddingValues = paddingValues,
                    selectedTabIndex = selectedTabIndex,
                    onTabSelected = { selectedTabIndex = it },
                    onNavigateToPlayground = onNavigateToPlayground,
                    onNavigateToReviews = onNavigateToReviews,
                    onNavigateToLineup = onNavigateToLineup,
                    onNavigateToPlayerProfile = onNavigateToPlayerProfile,
                    onLoadMoreComments = { viewModel.loadMoreComments(gameId) }
                )
            }
            is MatchDetailsUiState.Error -> {
                 if (state.message == "INSUFFICIENT_FUNDS") {
                    LaunchedEffect(Unit) { showInsufficientFundsDialog = true }
                 }
                 Box(modifier = Modifier
                     .fillMaxSize()
                     .padding(paddingValues), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = state.message, color = DangerRed)
                         Button(onClick = { viewModel.loadMatchDetails(gameId) }) {
                            Text(stringResource(R.string.action_retry))
                        }
                    }
                }
            }
            else -> {}
        }
    }
}

@Composable
fun MatchDetailsContentNew(
    match: Match,
    uiState: MatchDetailsUiState.Success,
    viewModel: MatchDetailsViewModel,
    paddingValues: PaddingValues,
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    onNavigateToPlayground: (String) -> Unit,
    onNavigateToReviews: (String, String) -> Unit,
    onNavigateToLineup: (String) -> Unit,
    onNavigateToPlayerProfile: (Int, String, String?) -> Unit,
    onLoadMoreComments: () -> Unit
) {
    val tabs = listOf(
        stringResource(id = R.string.tab_info),
        stringResource(id = R.string.tab_chat),
        stringResource(id = R.string.tab_reviews)
    )
    
    // Determine match state for Reviews tab
    // Logic: If status is 'finished', 'completed', 'played' -> Match Ended
    val isMatchEnded = match.status.lowercase() in listOf("finished", "completed", "played", "done")

    var showFullScreenGallery by remember { mutableStateOf(false) }
    var selectedMediaIndex by remember { mutableIntStateOf(0) }
    
    val playgroundMedia = match.playground.images.mapIndexed { index, url ->
        com.moveup.semicolonltd.domain.model.Media(
            id = index,
            url = url,
            type = "image",
            collection = "images"
        )
    }.let { list ->
        if (list.isEmpty() && match.playground.image.isNotEmpty()) {
            listOf(com.moveup.semicolonltd.domain.model.Media(id = 0, url = match.playground.image, type = "image", collection = "images"))
        } else list
    }

    if (showFullScreenGallery && playgroundMedia.isNotEmpty()) {
         com.moveup.semicolonltd.presentation.common.FullScreenMediaViewer(
            mediaList = playgroundMedia,
            initialIndex = selectedMediaIndex,
            onDismiss = { showFullScreenGallery = false }
        )
    }

    // Single scroll state for the whole screen
    val contentScrollState = rememberScrollState()
    val mainImage = match.playground.image.ifEmpty { match.playground.images.firstOrNull() ?: "" }

    // Track image section height to compute where the TabRow should be pinned
    val density = LocalDensity.current
    var imageHeightPx by remember { mutableIntStateOf(with(density) { 236.dp.roundToPx() }) }
    val tabBarHeightDp = 48.dp

    // TabRow slides from imageHeight down to 0 as you scroll, then stays pinned
    val tabBarOffsetPx by remember {
        derivedStateOf {
            (imageHeightPx - contentScrollState.value).coerceAtLeast(0)
        }
    }

    Box(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
    ) {
        // --- Single scrollable column: image + [tabBar spacer] + tab content ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(contentScrollState)
        ) {
            // Image section — measured so the TabRow knows where to start
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { size -> imageHeightPx = size.height }
            ) {
                ImageGallerySection(
                    image = mainImage,
                    gameId = match.id.toString(),
                    images = match.playground.images,
                    onImageClick = { currentImg ->
                        selectedMediaIndex = playgroundMedia.indexOfFirst { it.url == currentImg }.coerceAtLeast(0)
                        showFullScreenGallery = true
                    }
                )
            }

            // Placeholder height for the overlaid TabRow so content doesn't hide behind it
            Spacer(modifier = Modifier.height(tabBarHeightDp))

            // Tab-specific content (no own scroll — parent column handles it)
            when (selectedTabIndex) {
                0 -> InfoTabContent(
                    match = match,
                    onNavigateToPlayground = onNavigateToPlayground,
                    onNavigateToLineup = onNavigateToLineup,
                    onNavigateToPlayerProfile = onNavigateToPlayerProfile
                )
                1 -> ChatTabContent(
                    uiState = uiState,
                    onCommentChange = viewModel::updateCommentText,
                    onSubmitComment = viewModel::submitComment,
                    onLoadMore = onLoadMoreComments,
                    scrollState = contentScrollState
                )
                2 -> ReviewsTabContent(
                    match = match,
                    isMatchEnded = isMatchEnded,
                    onNavigateToReviews = onNavigateToReviews
                )
            }
        }

        // --- Overlaid TabRow: floats down from image bottom then sticks to screen top ---
        androidx.compose.material3.Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, tabBarOffsetPx) },
            color = Color.White,
            shadowElevation = if (tabBarOffsetPx == 0) 4.dp else 0.dp
        ) {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.White,
                contentColor = BluePrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = BluePrimary
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { onTabSelected(index) },
                        text = {
                            Text(
                                text = title,
                                fontSize = 16.sp,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTabIndex == index) BluePrimary else TextGray
                            )
                        }
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------
// TAB 1: INFO CONTENT
// -----------------------------------------------------------
@Composable
fun InfoTabContent(
    match: Match, 
    onNavigateToPlayground: (String) -> Unit, 
    onNavigateToLineup: (String) -> Unit,
    onNavigateToPlayerProfile: (Int, String, String?) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(match.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextBlack)
        Text(match.playground.name, fontSize = 14.sp, color = TextGray)

        Spacer(modifier = Modifier.height(16.dp))

        // Organizer
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable {
                onNavigateToPlayerProfile(match.organizer.id, "${match.organizer.firstName} ${match.organizer.lastName}", match.organizer.image)
            }
        ) {
            val organizerImage = match.organizer.image
             Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(LightBlueBg),
                contentAlignment = Alignment.Center
            ) {
                 if (organizerImage.isNotEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(organizerImage)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = BluePrimary)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("${match.organizer.firstName} ${match.organizer.lastName}", fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.role_match_organizer), fontSize = 12.sp, color = TextGray)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Date Card
        DateCard(match = match)

        Spacer(modifier = Modifier.height(16.dp))

        // Attendees Row (Dynamic)
        AttendeesSection(match = match, onClick = { onNavigateToLineup(match.id.toString()) })

        Spacer(modifier = Modifier.height(24.dp))

        // About
        Text(stringResource(R.string.title_about_match), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        
        val aboutText = match.about ?: stringResource(R.string.msg_no_description)
        var isExpanded by androidx.compose.runtime.remember(aboutText) { androidx.compose.runtime.mutableStateOf(false) }
        var showSeeMore by androidx.compose.runtime.remember(aboutText) { androidx.compose.runtime.mutableStateOf(false) }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = aboutText,
                color = TextGray,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                onTextLayout = { textLayoutResult ->
                    if (textLayoutResult.hasVisualOverflow) {
                        showSeeMore = true
                    }
                }
            )
            
            if (showSeeMore) {
                Text(
                    text = if (isExpanded) stringResource(R.string.action_see_less) else stringResource(R.string.action_see_more),
                    color = BluePrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable(
                            interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) { isExpanded = !isExpanded }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Details List
        DetailItem(
            icon = Icons.Default.LocationOn, 
            title = match.playground.name, 
            subtitle = match.playground.address, 
            hasArrow = true,
            onClick = { onNavigateToPlayground(match.playground.id.toString())}
        )
        DetailItem(Icons.Default.SportsSoccer, stringResource(R.string.format_a_side, match.playersPerSide), stringResource(R.string.type_friendly_match)) // Type hardcoded? Status?
        DetailItem(Icons.Default.Person, stringResource(R.string.label_gender), match.gender ?: stringResource(R.string.gender_co_ed))
        DetailItem(Icons.Default.AttachMoney, stringResource(R.string.label_price), stringResource(R.string.format_per_player, "${match.currency} ${match.price}"))

        Spacer(modifier = Modifier.height(24.dp))

        // Refund Policy (Static for now)
        Card(
            colors = CardDefaults.cardColors(containerColor = BluePrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.title_refund_policy), color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.msg_refund_short),
                    color = Color.White,
                    fontSize = 13.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(80.dp)) // Space for bottom bar
    }
}

// -----------------------------------------------------------
// TAB 2: CHAT CONTENT
// -----------------------------------------------------------
@Composable
fun ChatTabContent(
    uiState: MatchDetailsUiState.Success,
    onCommentChange: (String) -> Unit,
    onSubmitComment: () -> Unit,
    onLoadMore: () -> Unit,
    scrollState: androidx.compose.foundation.ScrollState,
    modifier: Modifier = Modifier
) {
    // Trigger loadMore when scrolling reaches near the bottom
    LaunchedEffect(scrollState.value) {
        if (scrollState.maxValue > 0 && scrollState.value >= scrollState.maxValue - 800) {
            if (uiState.comments.isNotEmpty()) {
                onLoadMore()
            }
        }
    }

    Column(modifier = modifier.padding(16.dp)) {
        Text(stringResource(R.string.title_comments), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.isCommentsLoading && uiState.comments.isEmpty()) {
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(100.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BluePrimary)
            }
        } else if (uiState.commentsError != null && uiState.comments.isEmpty()) {
            Text(
                text = uiState.commentsError,
                color = DangerRed,
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        } else if (uiState.comments.isEmpty()) {
            Text(stringResource(R.string.msg_no_comments_yet), fontSize = 14.sp, color = TextGray)
            Spacer(modifier = Modifier.height(16.dp))
        } else {
            // Display comments
            uiState.comments.forEach { comment ->
                CommentItem(
                    name = comment.user.name,
                    role = comment.user.location ?: "Player", // Fallback if no specific role
                    comment = comment.comment ?: "",
                    imageUrl = comment.user.image
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Shimmer appears at the BOTTOM when loading next page
            if (uiState.isChatLoadingMore) {
                repeat(3) {
                    com.moveup.semicolonltd.presentation.common.CommentItemShimmer()
                }
            }

            Spacer(modifier = Modifier.height(100.dp)) // Extra padding so chat isn't hidden by bottom bar
        }
    }
}

@Composable
fun ChatBottomBar(
    uiState: MatchDetailsUiState.Success,
    onCommentChange: (String) -> Unit,
    onSubmitComment: () -> Unit
) {
    androidx.compose.material3.Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp)) {
            OutlinedTextField(
                value = uiState.commentText,
                onValueChange = onCommentChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp, max = 100.dp),
                placeholder = { Text(stringResource(R.string.hint_send_message), fontSize = 13.sp, color = TextGray) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.LightGray,
                    focusedBorderColor = BluePrimary
                )
            )
            
            if (uiState.commentSubmissionError != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(uiState.commentSubmissionError, color = DangerRed, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = onSubmitComment,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                shape = RoundedCornerShape(8.dp),
                enabled = !uiState.isSubmittingComment && uiState.commentText.isNotBlank()
            ) {
                if (uiState.isSubmittingComment) {
                     CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.action_submit_message), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// -----------------------------------------------------------
// TAB 3: REVIEWS CONTENT (Conditional)
// -----------------------------------------------------------
@Composable
fun ReviewsTabContent(match: Match, isMatchEnded: Boolean, onNavigateToReviews: (String, String) -> Unit) {
    if (!isMatchEnded) {
        // --- STATE 1: MATCH NOT ENDED (Empty State) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.lottie_continue_to_login))
            val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.size(250.dp)
                )

                Spacer(modifier = Modifier.height(0.dp))
                Text(
                    stringResource(R.string.msg_no_reviews_available),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.Black,
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Button handled in main scaffold or here if Step 0 has custom button
                // For consistency with AddNewMatch, Step 0 often implies the start.
                // But here we put the button in the bottom bar for step 0..4?
                // Actually AddNewMatch puts bottom bar only for step 0..4 (Wait, AddNewMatch IntroStep doesn't have next button in bottom bar?)
                // Let's check AddNewMatch. It hides bottom bar for step 0?
                // AddNewMatch: if (currentStep in 0..4). so it DOES show bottom bar.
                // But in IntroStep of AddNewMatch, it doesn't seem to have a button inside content.
                // Ah, looking at AddNewMatchScreen.kt:
                // bottomBar is visible for 0..4.
                // if currentStep > 1 (Previous button).
                // Next Button logic: if currentStep == 4 "Create" else "Next".
                // So for Step 0, it shows "Next".
                // BUT, AddNewMatch IntroStep is just info.
                // Wait, AddPlayground IntroScreen had a button inside it in the previous version.
                // To match AddNewMatch style, we should rely on the bottom bar "Next" button to proceed from 0 to 1.
                // So we remove the button from IntroStep content.
            }


        }
    } else {
        // --- STATE 2: MATCH ENDED (Review List) ---
        Column(modifier = Modifier.padding(16.dp)) {
            
            // Section 1: Playground Reviews
            Text(stringResource(R.string.title_playground), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            ReviewRowItem(
                imageVector = Icons.Default.Stadium,
                title = match.playground.name,
                subtitle = match.playground.grassType, // Using grassType as subtitle for playground
                rating = match.playground.averageRating,
                onClick = { onNavigateToReviews("playground", match.playground.id.toString()) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: Player Reviews
            Text(stringResource(R.string.title_players), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            if (match.players.isNotEmpty()) {
                match.players.forEach { player ->
                    ReviewRowItem(
                        imageVector = Icons.Default.Person,
                        title = "${player.firstName} ${player.lastName}",
                        subtitle = player.position ?: "Player",
                        rating = player.averageRating,
                        imageUrl = player.image, // Pass image URL if available
                        onClick = { onNavigateToReviews("player", player.id.toString()) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            } else {
                 Text(stringResource(R.string.msg_no_players_review), fontSize = 14.sp, color = TextGray)
            }
            

            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// -----------------------------------------------------------
// HELPER COMPONENTS
// -----------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchTopBar(onBack: () -> Unit, onShare: () -> Unit) {
    TopAppBar(
        title = {
            Text(stringResource(R.string.title_match_details), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
        },
        actions = {
            IconButton(onClick = onShare) {
                Icon(Icons.Default.Share, contentDescription = stringResource(R.string.action_share)) 
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}

@Composable
fun ImageGallerySection(
    image: String, 
    gameId: String, 
    images: List<String> = emptyList(),
    onImageClick: (String) -> Unit = {},
    onThumbnailClick: (Int, String) -> Unit = { _, _ -> }
) {
    // State for the currently displayed image
    var currentImage by remember { mutableStateOf(image) }
    
    // Update if the main image prop changes
    LaunchedEffect(image) {
        if (currentImage.isEmpty() && image.isNotEmpty()) {
            currentImage = image
        }
    }

    Column {
        // Main Image
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(16.dp)) {
                
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.LightGray,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onImageClick(currentImage) }
            ) {
                if (currentImage.isNotEmpty()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(currentImage)
                                .placeholder(R.drawable.playgroundplaceholder)
                                .error(R.drawable.noaviableplayground)
                                .crossfade(true)
                                .build(),
                            contentDescription = stringResource(R.string.desc_main_image),
                            contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                     // Placeholder or Error
                     Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                         Icon(Icons.Default.Image, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                     }
                }
            }
        }

        // Thumbnails Row
        if (images.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                images.forEachIndexed { index, imageUrl ->
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray)
                            .clickable {
                                currentImage = imageUrl
                                onThumbnailClick(index, imageUrl)
                            }
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(imageUrl)
                                .placeholder(R.drawable.playgroundplaceholder)
                                .error(R.drawable.noaviableplayground)
                                .crossfade(true)
                                .build(),
                            contentDescription = stringResource(R.string.desc_thumbnail),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun DateCard(match: Match) {
    // Formatting
    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val dayFormat = SimpleDateFormat("dd", Locale.getDefault())
    val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
    val dayNameFormat = SimpleDateFormat("EEEE", Locale.getDefault())
    
    val dateObj = try { inputFormat.parse(match.date.split(" ")[0]) } catch (e: Exception) { null }
    val day = dateObj?.let { dayFormat.format(it) } ?: "00"
    val month = dateObj?.let { monthFormat.format(it) } ?: "ABC"
    val dayName = dateObj?.let { dayNameFormat.format(it) } ?: "Day"

    // Time formatting helper
    fun parseTime(timeStr: String): String {
         val inFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
         val outFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())
         return try {
             val t = inFmt.parse(timeStr) ?: return timeStr
             outFmt.format(t)
         } catch(e: Exception) { timeStr }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceBg),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(YellowAccent, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(day, fontWeight = FontWeight.Bold)
                    Text(month, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(dayName, fontWeight = FontWeight.Bold)
                Text("${parseTime(match.startTime)} - ${parseTime(match.endTime)}", fontSize = 12.sp, color = TextGray)
            }
        }
    }
}

@Composable
fun AttendeesSection(match: Match, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val displayPlayers = match.players.take(4)
        val remaining = match.playersCount
        // Mock logic for "Left"
        // total needed = playersPerSide * 2
        // left = total - playersCount
        // Ensure non-negative
        val needed = ((match.playersPerSide * 2) - match.playersCount).coerceAtLeast(0)
        
        // Use a Box to stack items or a Row with negative spacing
        Row(
            horizontalArrangement = Arrangement.spacedBy((-10).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
             displayPlayers.forEach { player ->
                 Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.Gray)
                        .border(1.dp, Color.White, CircleShape)
                ) {
                      AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(player.image)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
             }
        }
        
        Spacer(modifier = Modifier.width(if (displayPlayers.isNotEmpty()) 8.dp else 0.dp))
        
        Text(stringResource(R.string.format_attending, remaining), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.format_left, needed), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
        Spacer(modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun DetailItem(icon: ImageVector, title: String, subtitle: String, hasArrow: Boolean = false, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleAvatar(LightBlueBg, icon, BluePrimary)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, fontSize = 12.sp, color = TextGray)
        }
        if (hasArrow) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = TextGray, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun CommentItem(name: String, role: String, comment: String, imageUrl: String? = null) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                if (!imageUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(modifier = Modifier
                        .size(6.dp)
                        .background(Color.Red, CircleShape)) // Red dot
                }
                Text(role, fontSize = 12.sp, color = TextGray)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("“$comment”", fontSize = 13.sp, color = Color(0xFF555555), lineHeight = 18.sp)
    }
}

@Composable
fun ReviewRowItem(
    imageVector: ImageVector, 
    title: String, 
    subtitle: String, 
    rating: Double,
    imageUrl: String? = null,
    onClick: () -> Unit = {}
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                 if (!imageUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                 } else {
                    Icon(imageVector, contentDescription = null, tint = Color.White)
                 }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Text
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, fontSize = 12.sp, color = TextGray)
            }
            
            // Rating
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(String.format(java.util.Locale.US, "%.2f", rating), color = Color(0xFFFFC107), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextGray, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun BottomJoinButton(price: String, onJoinClick: () -> Unit) {
    Surface(shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(stringResource(R.string.label_total_price), fontSize = 12.sp, color = TextGray)
                Text(price, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(24.dp))
            Button(
                onClick = onJoinClick,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(stringResource(R.string.view_line_up), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun CircleAvatar(bgColor: Color, icon: ImageVector, iconTint: Color, size: androidx.compose.ui.unit.Dp = 48.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(bgColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = iconTint)
    }
}
