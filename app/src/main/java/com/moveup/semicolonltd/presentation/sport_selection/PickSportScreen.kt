package com.moveup.semicolonltd.presentation.sport_selection

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.presentation.common.SportItemShimmer
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay

// 1. Data Model for a Sport Option
data class SportOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val imageUrl: String? = null,
    val status: Boolean = true
)

val backgroundColor = Color(0xFFF9F9F9)



@Composable
fun PickSportScreen(
    onBackClick: () -> Unit,
    onNavigateNext: (String, String?) -> Unit,
    showBottomBar: Boolean = false,
    onHomeClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    pickSportViewModel: PickSportViewModel = hiltViewModel()
) {
    // Observe selected role
    val selectedRole by pickSportViewModel.selectedSport.collectAsState()
    
    // Observer categories from API
    val categories by pickSportViewModel.categories.collectAsState()
    val isLoading by pickSportViewModel.isLoading.collectAsState()
    
    // Map categories to SportOptions
    val sports = remember(categories) {
        categories.map { category ->
            SportOption(
                id = category.id.toString(),
                title = category.name,
                subtitle = "Select ${category.name}", // Placeholder subtitle
                emoji = "🏅", // Placeholder emoji
                imageUrl = category.image,
                status = category.status
            )
        }
    }
    
    // We need to get the role from UserPreferencesManager
    // Let's create a simple way to access it
    val viewModel: com.moveup.semicolonltd.presentation.auth.LoginViewModel = hiltViewModel()
    val userRole by viewModel.selectedRole.collectAsState()
    
    // State to control whether loading is complete
    var isLoadingComplete by remember { mutableStateOf(showBottomBar) }


        SportSelectionContent(
            onBackClick = onBackClick,
            onNavigateNext = { sportId ->
                pickSportViewModel.selectSport(sportId) // Save sport
                onNavigateNext(sportId, userRole) // Pass both sportId and role
            },
            showBottomBar = showBottomBar,
            onHomeClick = onHomeClick,
            onProfileClick = onProfileClick,
            onSportSelected = { sportId ->
                if (showBottomBar) {
                    pickSportViewModel.selectSport(sportId)
                }
            },
            initialSportId = selectedRole, // This is actually the sport ID from ViewModel,
            sports = sports,
            isLoading = isLoading
        )


}

@Composable
fun SportLoaderScreen(onLoadingComplete: () -> Unit) {
    // --- State Management ---
    var targetProgress by remember { mutableFloatStateOf(0f) }

    // Smoothly animate the float value for the Circle
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "progress"
    )

    // Smoothly animate the Integer value for the text (0 to 100)
    val percentageCounter by animateIntAsState(
        targetValue = (targetProgress * 100).toInt(),
        animationSpec = tween(durationMillis = 1500),
        label = "percentage"
    )

    // Determine the Text            // Dynamic Header Text
            val headerText = when {
                percentageCounter < 50 -> stringResource(R.string.sport_loader_header_1)
                percentageCounter < 90 -> stringResource(R.string.sport_loader_header_2)
                else -> stringResource(R.string.sport_loader_header_3)
            } // Colors
    val primaryBlue = Color(0xFF007AFF)

    // --- Simulation Logic ---
    LaunchedEffect(Unit) {
        // Step 1: Start -> 50%
        delay(500)
        targetProgress = 0.5f
        
        // Step 2: Wait, then -> 90%
        delay(1500)
        targetProgress = 0.9f

        // Step 3: Wait, then -> 100%
        delay(1500)
        targetProgress = 1f
        
        // Wait a bit then transition to sport selection
        delay(800)
        onLoadingComplete()
    }

    Scaffold(
        modifier = Modifier.background(backgroundColor).systemBarsPadding(),
        containerColor = backgroundColor
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // 1. Header Text (Top)
            Spacer(modifier = Modifier.height(40.dp))
            Text(
                text = headerText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp,
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Circular Loader (Center)
            Spacer(modifier = Modifier.weight(1f))
            
            Box(contentAlignment = Alignment.Center) {
                // The Custom Circular Progress Bar
                CustomCircularProgress(
                    progress = animatedProgress,
                    size = 200.dp,
                    color = primaryBlue,
                    trackColor = Color.LightGray.copy(alpha = 0.4f),
                    strokeWidth = 16.dp
                )
                
                // The Percentage Text
                Text(
                    text = "$percentageCounter%",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF424242)
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))

            // 3. Checklist Items (Bottom)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Checklist Items
                val checklistItems = listOf(
                    ChecklistItemData(
                        text = stringResource(R.string.sport_loader_item_1),
                        isVisible = percentageCounter > 10,
                        isChecked = percentageCounter > 40
                    ),
                    ChecklistItemData(
                        text = stringResource(R.string.sport_loader_item_2),
                        isVisible = percentageCounter > 50,
                        isChecked = percentageCounter > 85
                    ),
                )

                checklistItems.forEach { item ->
                    if (item.isVisible) {
                        ChecklistItem(
                            text = item.text,
                            isCompleted = item.isChecked,
                            isActive = !item.isChecked && percentageCounter > 0 // Simple active logic
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun SportSelectionContent(
    onBackClick: () -> Unit,
    onNavigateNext: (String) -> Unit,
    showBottomBar: Boolean,
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit,
    onSportSelected: (String) -> Unit = {},
    initialSportId: String? = null,
    sports: List<SportOption>,
    isLoading: Boolean = false
) {
    // State: Tracks which sport is currently selected
    var selectedSportId by remember { mutableStateOf(initialSportId ?: "") }
    
    // Ensure we have a selection if initial is empty but sports are available
    LaunchedEffect(sports) {
         if (selectedSportId.isEmpty() && sports.isNotEmpty()) {
             selectedSportId = sports.first().id
         }
    }

    // Sync with initial value change (e.g. from ViewModel load)
    LaunchedEffect(initialSportId) {
        if (!initialSportId.isNullOrEmpty()) {
            selectedSportId = initialSportId
        }
    }

    // Colors
    val primaryBlue = Color(0xFF007AFF)
    val backgroundWhite = Color(0xFFF9F9F9)
    val TextColor = Color.Black

    Scaffold(
        modifier = Modifier.background(backgroundColor).systemBarsPadding(),
        containerColor =backgroundColor,
        topBar = {
            if (!showBottomBar) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.padding(top = 16.dp, start = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        bottomBar = {
            if (showBottomBar) {
                com.moveup.semicolonltd.presentation.common.HomeBottomNavigation(
                    currentRoute = "sports",
                    onHomeClick = onHomeClick,
                    onSearchClick = {}, // Sports page doesn't navigate to search typically
                    onMatchesClick = {}, // Already on sports
                    onWalletClick = {}, // Not implemented in this screen
                    onProfileClick = onProfileClick
                )
            } else {
                Button(
                    onClick = { onNavigateNext(selectedSportId) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                        .height(56.dp)
                ) {
                    Text(
                        text = stringResource(R.string.action_get_started),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            
            // Header Text
            Text(
                text = stringResource(R.string.pick_sport_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,
                lineHeight = 36.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            )

            // Info Banner (Gray Box)
            InfoBanner()

            Spacer(modifier = Modifier.height(24.dp))

            // Sport List
            // Sport List
            if (isLoading) {
                 repeat(5) {
                     SportItemShimmer()
                     Spacer(modifier = Modifier.height(16.dp))
                 }
            } else {
                sports.forEach { sport ->
                    SportItemCard(
                        sport = sport,
                        isSelected = selectedSportId == sport.id,
                        onSelect = { 
                            if (sport.status) {
                                selectedSportId = sport.id
                                onSportSelected(sport.id)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

// --- Custom Circular Progress ---
@Composable
fun CustomCircularProgress(
    progress: Float,
    size: Dp,
    color: Color,
    trackColor: Color,
    strokeWidth: Dp
) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
        
        // 1. Draw Track (Gray Circle)
        drawCircle(
            color = trackColor,
            style = stroke
        )

        // 2. Draw Progress (Blue Arc)
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360 * progress,
            useCenter = false,
            style = stroke,
            size = Size(size.toPx(), size.toPx()),
            topLeft = Offset(0f, 0f)
        )
    }
}

// Data class for checklist items
data class ChecklistItemData(
    val text: String,
    val isVisible: Boolean,
    val isChecked: Boolean
)

// --- Checklist Item Component ---
@Composable
fun ChecklistItem(
    text: String,
    isCompleted: Boolean,
    isActive: Boolean
) {
    val iconTint = when {
        isCompleted -> Color(0xFF007AFF).copy(alpha = 0.3f)
        isActive -> Color(0xFFFFC107)
        else -> Color.LightGray
    }

    val textColor = if (isActive || isCompleted) Color(0xFF212121) else Color.Gray

    Row(verticalAlignment = Alignment.Top) {
        if (isCompleted) {
             Icon(
                 imageVector = Icons.Default.Check,
                 contentDescription = null,
                 tint = Color(0xFF007AFF),
                 modifier = Modifier.size(24.dp)
             )
        } else {
             Icon(
                 imageVector = Icons.Default.Check,
                 contentDescription = null,
                 tint = iconTint,
                 modifier = Modifier.size(24.dp)
             )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = text,
            fontSize = 14.sp,
            color = textColor,
            fontWeight = if(isActive) FontWeight.SemiBold else FontWeight.Normal,
            lineHeight = 20.sp
        )
    }
}

@Composable
fun InfoBanner() {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7FF)), // Light Blue
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.pick_sport_subtitle),
                fontSize = 14.sp,
                color = Color.Black
            )
        }
    }
}

@Composable
fun SportItemCard(
    sport: SportOption,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val selectedYellow = Color(0xFFF5C518)
    val unselectedWhite = Color.White
    val selectedBorder = Color(0xFF007AFF)
    val unselectedBorder = Color.LightGray.copy(alpha = 0.5f)
    
    // Dim if disabled
    val alpha = if (sport.status) 1f else 0.5f

    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) selectedYellow else unselectedWhite, 
        label = "bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) selectedBorder else unselectedBorder, 
        label = "border"
    )
    
    val titleColor = if (isSelected) Color.White else Color.Black
    val subtitleColor = if (isSelected) Color.White.copy(alpha = 0.9f) else Color.Black

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor.copy(alpha = alpha),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(enabled = sport.status) { onSelect() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Transparent)
                .graphicsLayer(alpha = alpha), // Apply opacity to icon/image
            contentAlignment = Alignment.Center
        ) {
            if (!sport.imageUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(sport.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit, // Use Fit to show full icon/logo
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(text = sport.emoji, fontSize = 40.sp)
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = sport.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor.copy(alpha = alpha) // Apply opacity to text
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = sport.subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = subtitleColor.copy(alpha = alpha), // Apply opacity to text
                lineHeight = 18.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PickSportPreview() {
//    PickSportScreen(onBackClick = {}, onNavigateNext = {})
}
