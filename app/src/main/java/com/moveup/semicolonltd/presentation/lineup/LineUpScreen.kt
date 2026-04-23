package com.moveup.semicolonltd.presentation.lineup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TopAppBar
import com.moveup.semicolonltd.presentation.settings.ConfirmationDialog
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.filled.SentimentVeryDissatisfied
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.presentation.lineup.components.LineupResultDialog
import com.moveup.semicolonltd.presentation.match_details.TextGray
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.style.TextAlign
import com.airbnb.lottie.compose.*
import androidx.compose.material.icons.filled.Close

fun String.toSportType(): SportType {
    return when (this) {
        "football" -> SportType.FOOTBALL
        "basketball" -> SportType.BASKETBALL
        "tennis" -> SportType.TENNIS
        else -> SportType.FOOTBALL // Default fallback if ID doesn't match
    }
}
// ==========================================
// 1. CONFIGURATION & COLORS
// ==========================================

enum class SportType { FOOTBALL, TENNIS, BASKETBALL }
enum class TeamColor { BLUE, RED }

// --- Football Colors ---
val GrassDark = Color(0xFF4B6440)
val GrassLight = Color(0xFF587045)

// --- Tennis Colors (Blue Court) ---
val TennisBlueDark = Color(0xFF3E5F8A)
val TennisBlueLight = Color(0xFF4A6FA5)
val TennisLines = Color(0xFFFFFFFF)

// --- Basketball Colors (Wood) ---
val WoodDark = Color(0xFFC68E56)
val WoodLight = Color(0xFFD6A066)
val BasketballLines = Color(0xFFFFFFFF)

// --- Common Colors ---
val PrimaryBlue = Color(0xFF007AFF)
val PrimaryRed = Color(0xFFD32F2F)
val TextDark = Color(0xFF1D1D1D)
val TextGrey = Color(0xFF8E8E93)
val FieldLineColor = Color(0x80FFFFFF)

// 2. Data Models
data class Player(
    val id: Int,
    val name: String,
    val role: String,
    val imageUrl: String? = null
)

// ==========================================
// 3. MAIN SCREEN
// ==========================================

@Composable
fun LineUpScreen(
    matchId: String,
    isGuest: Boolean = false,
    onBackClick: () -> Unit,
    onNavigateToLogin: () -> Unit = {},
    onNavigateToSignUp: () -> Unit = {},
    onNavigateToPlayerProfile: (Int, String, String?) -> Unit = { _, _, _ -> },
    onNavigateToWallet: () -> Unit = {},
    onNavigateToMatches: () -> Unit = {},
    viewModel: LineUpViewModel = hiltViewModel()
) {
    // --- STATE ---
    val lineUpState by viewModel.lineUpState.collectAsState()
    val joinMatchState by viewModel.joinMatchState.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    
    var showLoginDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showInsufficientFundsDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showCancelConfirmation by remember { mutableStateOf(false) }
    var showCancelSuccess by remember { mutableStateOf(false) }
    var showCancelError by remember { mutableStateOf(false) }
    var showJoinConfirmation by remember { mutableStateOf(false) }
    
    // Selected slot info (preview before join)
    var selectedTeam by remember { mutableStateOf<TeamColor?>(null) }
    var selectedSlotIndex by remember { mutableStateOf<Int?>(null) }
    
    // Initial Load
    LaunchedEffect(matchId) {
        viewModel.loadLineup(matchId)
        if (!isGuest) {
            viewModel.loadUserProfile()
        }
    }
    
    // Monitor join match state
    LaunchedEffect(joinMatchState) {
        when (joinMatchState) {
            is JoinMatchState.Success -> {
                showSuccessDialog = true
                viewModel.resetJoinState()
            }
            is JoinMatchState.Error -> {
                val msg = (joinMatchState as JoinMatchState.Error).message
                errorMessage = msg
                if (msg == "INSUFFICIENT_FUNDS" || msg.contains("fund", ignoreCase = true) || msg.contains("balance", ignoreCase = true)) {
                    showInsufficientFundsDialog = true
                } else {
                    showErrorDialog = true
                }
                viewModel.resetJoinState()
            }
            else -> {}
        }
    }
    
    // Monitor cancel match state
    val cancelMatchState by viewModel.cancelMatchState.collectAsState()
    LaunchedEffect(cancelMatchState) {
        when (cancelMatchState) {
            is CancelMatchState.Success -> {
                showCancelSuccess = true
                viewModel.resetCancelState()
            }
            is CancelMatchState.Error -> {
                errorMessage = (cancelMatchState as CancelMatchState.Error).message
                showCancelError = true
                viewModel.resetCancelState()
            }
            else -> {}
        }
    }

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
    
    // Clear selection on success
    LaunchedEffect(showSuccessDialog) {
        if (showSuccessDialog) {
            selectedTeam = null
            selectedSlotIndex = null
        }
    }
    
    // Success Dialog  
    if (showSuccessDialog) {
        LineupResultDialog(
            onDismiss = { showSuccessDialog = false },
            isSuccess = true,
            message = stringResource(R.string.msg_join_success)
        )
    }
    
    // Error Dialog
    if (showErrorDialog) {
        LineupResultDialog(
            onDismiss = { 
                showErrorDialog = false
                if (errorMessage.contains("fund", ignoreCase = true) || errorMessage.contains("balance", ignoreCase = true)) {
                    onNavigateToWallet()
                }
            },
            isSuccess = false,
            message = errorMessage
        )
    }
    
    // Insufficient Funds Dialog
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
                    Text(stringResource(R.string.action_charge_wallet), color = PrimaryBlue, fontWeight = FontWeight.Bold)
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
    
    if (showCancelConfirmation) {
        CancelMatchConfirmationDialog(
            onDismiss = { showCancelConfirmation = false },
            onConfirm = {
                showCancelConfirmation = false
                val match = (lineUpState as? LineUpUiState.Success)?.match
                if (match != null) {
                    viewModel.cancelMatch(match.id)
                }
            }
        )
    }
    
    if (showCancelSuccess) {
        LineupResultDialog(
            onDismiss = { 
                showCancelSuccess = false
                onNavigateToMatches() // Navigate to matches screen after cancellation
            },
            isSuccess = true,
            message = stringResource(R.string.msg_cancel_success)
        )
    }
    
    if (showCancelError) {
        LineupResultDialog(
            onDismiss = { showCancelError = false },
            isSuccess = false,
            message = errorMessage
        )
    }

    if (showJoinConfirmation) {
        JoinMatchConfirmationDialog(
            onDismiss = { showJoinConfirmation = false },
            onConfirm = {
                showJoinConfirmation = false
                val currentMatch = (lineUpState as? LineUpUiState.Success)?.match
                if (currentMatch != null) {
                    val teamSide = if (selectedTeam == TeamColor.RED) "White" else "Dark"
                    viewModel.joinMatch(currentMatch.id, teamSide)
                }
            }
        )
    }

    Scaffold(
        topBar = {
             // We can pass current sport here if we have it, or defaults
             // For now we might need to assume a default if loading or get it from state
             val sport = (lineUpState as? LineUpUiState.Success)?.match?.playground?.categoryId?.let { 
                 // Simple mapping logic, or use default
                 // Assuming category maps to sport name roughly or use hardcoded for now until category structure is known
                 SportType.FOOTBALL 
             } ?: SportType.FOOTBALL
             
            TopLineUpBar(
                onBackClick = onBackClick,
                currentSport = sport,
                onSportChange = { /* Prevent changing sport in this view for now as it comes from match */ }
            )
        },
        bottomBar = {
             val price = (lineUpState as? LineUpUiState.Success)?.match?.price?.toString() ?: "0"
            val currentMatch = (lineUpState as? LineUpUiState.Success)?.match
            val currentUserId = userProfile?.id
            val organizerId = currentMatch?.organizer?.id
            val isOrganizer = currentUserId != null && organizerId != null && currentUserId == organizerId
            val isUserJoined = currentMatch?.players?.any { it.id == currentUserId } == true
            val hasSlotSelected = selectedTeam != null && selectedSlotIndex != null
            
            if (currentMatch?.status?.lowercase() !in listOf("cancelled", "canceled")) {
                LineUpBottomBar(
                    price = "$$price",
                    isJoined = isUserJoined,
                    isOrganizer = isOrganizer,
                    matchStatus = currentMatch?.status,
                    isJoinEnabled = !isUserJoined && hasSlotSelected,
                    isLoading = joinMatchState is JoinMatchState.Loading || cancelMatchState is CancelMatchState.Loading,
                    onJoinClick = {
                        if (isGuest) {
                            showLoginDialog = true
                        } else if (!isUserJoined && selectedTeam != null) {
                            if (currentMatch != null) {
                                showJoinConfirmation = true
                            }
                        }
                    },
                    onCancelClick = {
                        showCancelConfirmation = true
                    }
                )
            }
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (val state = lineUpState) {
                is LineUpUiState.Loading -> {
                     Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                         CircularProgressIndicator(color = PrimaryBlue)
                     }
                }
                is LineUpUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = stringResource(R.string.msg_error_load_lineup), color = Color.Red)
                    }
                }
                is LineUpUiState.Success -> {
                    val match = state.match
                    // Determine sport type logic - ideally needs mapping from categoryId or similar
                    // defaulting to Football for now or checking playground name/type
                    val currentSport = SportType.FOOTBALL // Placeholder logic
                    
                    val apiTeamSize = match.playersPerSide
                    
                    // Populate players
                    // Update filters to check for "White"/"Red" and "Black"/"Blue"/"Dark" since API sends "White"
                    // and response suggests "dark" team counts.
                    val redTeamState = remember(match) {
                        mutableStateMapOf<Int, Player>().apply {
                            val redPlayers = match.players.filter { 
                                val side = it.teamSide ?: ""
                                side.equals("white", ignoreCase = true) || side.equals("red", ignoreCase = true)
                            }
                             redPlayers.forEachIndexed { index, domainPlayer ->
                                if (index < apiTeamSize) {
                                    this[index] = Player(
                                        id = domainPlayer.id,
                                        name = domainPlayer.firstName, 
                                        role = domainPlayer.position ?: "PLY",
                                        imageUrl = domainPlayer.image
                                    )
                                }
                            }
                        }
                    }

                    val blueTeamState = remember(match) {
                         mutableStateMapOf<Int, Player>().apply {
                            val bluePlayers = match.players.filter { 
                                val side = it.teamSide ?: ""
                                side.equals("black", ignoreCase = true) || 
                                side.equals("blue", ignoreCase = true) ||
                                side.equals("dark", ignoreCase = true)
                            }
                            bluePlayers.forEachIndexed { index, domainPlayer ->
                                if (index < apiTeamSize) {
                                    this[index] = Player(
                                        id = domainPlayer.id,
                                        name = domainPlayer.firstName, 
                                        role = domainPlayer.position ?: "PLY",
                                        imageUrl = domainPlayer.image
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                    ) {
                        val formattedDate = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchDate(match.date)
                        val formattedTime = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchTime(match.startTime)
                        val organizerNick = match.organizer.nickName ?: "${match.organizer.firstName} ${match.organizer.lastName}"
                        
                        MatchHeader(
                            matchName = match.name,
                            dateTime = "$formattedDate $formattedTime @$organizerNick"
                        )
                        Spacer(modifier = Modifier.height(16.dp))
            
                        // --- THE FIELD CARD ---
                        SportsFieldCard(
                            sportType = currentSport,
                            teamSize = apiTeamSize,
                            redTeamPlayers = redTeamState,
                            blueTeamPlayers = blueTeamState,
                            selectedTeam = selectedTeam,
                            selectedSlotIndex = selectedSlotIndex,
                            previewUser = userProfile,
                            onNavigateToPlayerProfile = onNavigateToPlayerProfile,
                            onSlotClick = { team, index ->
                                val currentUserProfile = userProfile // Store in local variable for smart cast
                                if (!isGuest && currentUserProfile != null) {
                                    // Check if user already joined
                                    val isUserAlreadyJoined = match.players.any { it.id == currentUserProfile.id }
                                    if (isUserAlreadyJoined) {
                                        return@SportsFieldCard // User already joined, can't select another slot
                                    }
                                    
                                    // Check if slot is empty
                                    val players = if (team == TeamColor.RED) redTeamState else blueTeamState
                                    if (!players.containsKey(index)) {
                                        // Empty slot - select it for preview
                                        selectedTeam = team
                                        selectedSlotIndex = index
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(100.dp))
                    }
                }
                is LineUpUiState.Idle -> {}
            }
        }
    }
}

// ==========================================
// 4. COMPONENTS
// ==========================================

@Composable
fun SportsFieldCard(
    sportType: SportType,
    teamSize: Int,
    redTeamPlayers: Map<Int, Player>,
    blueTeamPlayers: Map<Int, Player>,
    selectedTeam: TeamColor?,
    selectedSlotIndex: Int?,
    previewUser: UserProfile?,
    onNavigateToPlayerProfile: (Int, String, String?) -> Unit,
    onSlotClick: (TeamColor, Int) -> Unit
) {
    // Height Calculation
    val minHeight = 550.dp
    // Tennis and Basketball need more space per player visually
    val heightPerPlayer = if (sportType == SportType.FOOTBALL) 90.dp else 130.dp
    val headerSpace = 80.dp

    val calculatedHeight = (heightPerPlayer * teamSize) + headerSpace

    // FIX 1: Use maxOf to compare Dp values
    val finalHeight = maxOf(minHeight, calculatedHeight)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(finalHeight)
            .clip(RoundedCornerShape(16.dp))
    ) {
        // --- DRAWING LAYER ---
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (sportType) {
                SportType.FOOTBALL -> drawFootballField()
                SportType.TENNIS -> drawTennisCourt()
                SportType.BASKETBALL -> drawBasketballCourt()
            }
        }

        // --- CONTENT LAYER ---
        Row(modifier = Modifier.fillMaxSize()) {
            TeamColumn(
                modifier = Modifier.weight(1f),
                teamName = stringResource(R.string.label_white_team),
                teamColor = TeamColor.RED, // Logical Red -> Visual White
                teamSize = teamSize,
                playersMap = redTeamPlayers,
                selectedSlotIndex = if (selectedTeam == TeamColor.RED) selectedSlotIndex else null,
                previewUser = previewUser,
                onNavigateToPlayerProfile = onNavigateToPlayerProfile,
                onSlotClick = onSlotClick
            )
            TeamColumn(
                modifier = Modifier.weight(1f),
                teamName = stringResource(R.string.label_black_team),
                teamColor = TeamColor.BLUE, // Logical Blue -> Visual Black
                teamSize = teamSize,
                playersMap = blueTeamPlayers,
                selectedSlotIndex = if (selectedTeam == TeamColor.BLUE) selectedSlotIndex else null,
                previewUser = previewUser,
                onNavigateToPlayerProfile = onNavigateToPlayerProfile,
                onSlotClick = onSlotClick
            )
        }
    }
}

// --- DRAWING IMPLEMENTATIONS ---

fun DrawScope.drawFootballField() {
    val canvasWidth = size.width
    val canvasHeight = size.height

    // 1. Grass Stripes
    val fixedStripeHeight = 150f
    val rowCount = (canvasHeight / fixedStripeHeight).toInt() + 1
    for (i in 0 until rowCount) {
        val color = if (i % 2 == 0) GrassDark else GrassLight
        val yPos = i * fixedStripeHeight
        val h = if (yPos + fixedStripeHeight > canvasHeight) canvasHeight - yPos else fixedStripeHeight

        drawRect(
            color = color,
            topLeft = Offset(0f, yPos),
            size = Size(canvasWidth, h)
        )
    }

    // 2. Markings
    val stroke = 2.dp.toPx()

    drawLine(
        color = FieldLineColor,
        start = Offset(0f, canvasHeight / 2),
        end = Offset(canvasWidth, canvasHeight / 2),
        strokeWidth = stroke
    )

    // FIX 2: Use lowercase 'style'
    drawCircle(
        color = FieldLineColor,
        radius = canvasWidth * 0.22f,
        center = center,
        style = Stroke(width = stroke)
    )

    drawCircle(
        color = FieldLineColor,
        radius = 4.dp.toPx(),
        center = center
    )
}

fun DrawScope.drawTennisCourt() {
    val w = size.width
    val h = size.height

    // Background
    drawRect(color = TennisBlueDark)

    // Inner court
    val marginX = w * 0.15f
    val marginY = h * 0.05f
    drawRect(
        color = TennisBlueLight,
        topLeft = Offset(marginX, marginY),
        size = Size(w - (marginX * 2), h - (marginY * 2))
    )

    // Lines
    val stroke = 2.dp.toPx()
    val lineColor = TennisLines.copy(alpha = 0.6f)

    // Outer Boundary
    drawRect(
        color = lineColor,
        topLeft = Offset(marginX, marginY),
        size = Size(w - (marginX * 2), h - (marginY * 2)),
        style = Stroke(width = stroke)
    )

    // Singles Sidelines
    val alleyWidth = w * 0.08f
    drawLine(lineColor, Offset(marginX + alleyWidth, marginY), Offset(marginX + alleyWidth, h - marginY), stroke)
    drawLine(lineColor, Offset(w - marginX - alleyWidth, marginY), Offset(w - marginX - alleyWidth, h - marginY), stroke)

    // Net
    drawLine(lineColor, Offset(marginX - 20f, h / 2), Offset(w - marginX + 20f, h / 2), stroke * 1.5f)

    // Service Lines
    val serviceLineOffset = h * 0.25f
    drawLine(lineColor, Offset(marginX + alleyWidth, h/2 - serviceLineOffset), Offset(w - marginX - alleyWidth, h/2 - serviceLineOffset), stroke)
    drawLine(lineColor, Offset(marginX + alleyWidth, h/2 + serviceLineOffset), Offset(w - marginX - alleyWidth, h/2 + serviceLineOffset), stroke)

    // Center Service Line
    drawLine(lineColor, Offset(w/2, h/2 - serviceLineOffset), Offset(w/2, h/2 + serviceLineOffset), stroke)
}

fun DrawScope.drawBasketballCourt() {
    val w = size.width
    val h = size.height

    // Wood Floor
    drawRect(color = WoodDark)
    val plankWidth = 60f
    val plankCount = (w / plankWidth).toInt() + 1
    for(i in 0 until plankCount) {
        drawLine(
            color = WoodLight.copy(alpha = 0.3f),
            start = Offset(i * plankWidth, 0f),
            end = Offset(i * plankWidth, h),
            strokeWidth = 2f
        )
    }

    // Markings
    val stroke = 2.dp.toPx()
    val lineColor = BasketballLines.copy(alpha = 0.7f)

    // Center Line
    drawLine(lineColor, Offset(0f, h/2), Offset(w, h/2), stroke)

    drawCircle(
        color = lineColor,
        radius = w * 0.18f,
        center = center,
        style = Stroke(width = stroke)
    )

    // The Key - Top
    val keyWidth = w * 0.4f
    val keyHeight = h * 0.15f

    drawRect(
        color = lineColor,
        topLeft = Offset((w - keyWidth)/2, 0f),
        size = Size(keyWidth, keyHeight),
        style = Stroke(width = stroke)
    )

    drawArc(
        color = lineColor,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset((w - keyWidth)/2, keyHeight - (keyWidth/2)),
        size = Size(keyWidth, keyWidth),
        style = Stroke(width = stroke)
    )

    // The Key - Bottom
    drawRect(
        color = lineColor,
        topLeft = Offset((w - keyWidth)/2, h - keyHeight),
        size = Size(keyWidth, keyHeight),
        style = Stroke(width = stroke)
    )

    drawArc(
        color = lineColor,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset((w - keyWidth)/2, h - keyHeight - (keyWidth/2)),
        size = Size(keyWidth, keyWidth),
        style = Stroke(width = stroke)
    )
}

// ==========================================
// 5. HELPER COMPOSABLES
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopLineUpBar(
    onBackClick: () -> Unit,
    currentSport: SportType,
    onSportChange: (SportType) -> Unit
) {
    TopAppBar(
        title = {
            var expanded by remember { mutableStateOf(false) }
            Box {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { expanded = true }
                ) {
                    Text(
                        text = stringResource(R.string.title_line_up),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.SportsSoccer, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    SportType.values().forEach { sport ->
                        DropdownMenuItem(
                            text = { Text(sport.name) },
                            onClick = {
                                onSportChange(sport)
                                expanded = false
                            }
                        )
                    }
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
        },
        actions = {
            IconButton(onClick = {}) {
                Icon(Icons.Default.Share, contentDescription = stringResource(R.string.action_share), modifier = Modifier.size(20.dp))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}

@Composable
fun MatchHeader(matchName: String, dateTime: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = matchName,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            // The user's image shows "Wednesday 4:00 PM @Mohamed Alaa"
            Text(
                text = dateTime,
                style = MaterialTheme.typography.bodySmall.copy(color = TextGray)
            )
        }
        Image(
            painter = painterResource(R.drawable.highlight_),
            contentDescription = "",
            // Handle crash if drawable doesn't exist in preview
            modifier = Modifier.size(40.dp)
        )
    }
}

@Composable
fun TeamColumn(
    modifier: Modifier = Modifier,
    teamName: String,
    teamColor: TeamColor,
    teamSize: Int,
    playersMap: Map<Int, Player>,
    selectedSlotIndex: Int?,
    previewUser: UserProfile?,
    onNavigateToPlayerProfile: (Int, String, String?) -> Unit,
    onSlotClick: (TeamColor, Int) -> Unit
) {
    val isBlue = teamColor == TeamColor.BLUE

    // --- COLORS ---
    val teamBgColor = if (isBlue) TextDark else Color.White
    val teamTextColor = if (isBlue) Color.White else Color.Black
    val teamBorderColor = if (isBlue) Color.Transparent else Color(0xFFE0E0E0)

    Column(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = teamBgColor,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, teamBorderColor),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Text(
                text = teamName,
                color = teamTextColor,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            repeat(teamSize) { index ->
                val player = playersMap[index]
                val isSelectedSlot = selectedSlotIndex == index

                Box(
                    modifier = Modifier
                        .padding(4.dp)

                ) {
                    if (player != null) {
                        PlayerItem(player, teamColor, index, onNavigateToPlayerProfile = onNavigateToPlayerProfile, onSlotClick = onSlotClick)
                    } else if (isSelectedSlot && previewUser != null) {
                        // Show preview of user's image with gray overlay
                        PreviewPlayerSlot(previewUser, teamColor, index, onSlotClick = onSlotClick)
                    } else {
                        EmptyPlayerSlot(teamColor, index, onSlotClick = onSlotClick)
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerItem(player: Player, teamColor: TeamColor, index:Int, onNavigateToPlayerProfile: (Int, String, String?) -> Unit, onSlotClick: (TeamColor, Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AsyncImage(
            model = player.imageUrl,
            contentDescription = player.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape)
                .clickable { 
                    onNavigateToPlayerProfile(player.id, player.name, player.imageUrl)
                }
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = player.role,
            style = MaterialTheme.typography.labelMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun PreviewPlayerSlot(
    user: UserProfile,
    teamColor: TeamColor,
    index: Int,
    onSlotClick: (TeamColor, Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            // User's image
            AsyncImage(
                model = user.image,
                contentDescription = user.firstName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(2.dp, Color.White, CircleShape)
                    .clickable { onSlotClick(teamColor, index) }
            )
            // Gray overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color.Gray.copy(alpha = 0.6f))
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.label_preview),
            style = MaterialTheme.typography.labelMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
    }
}


@Composable
fun EmptyPlayerSlot( teamColor: TeamColor,index:Int   ,onSlotClick: (TeamColor, Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp).clickable { onSlotClick(teamColor, index) },
            contentAlignment = Alignment.Center
        ) {
            // Background Shape
            Image(
                painter = painterResource(id = R.drawable.ovalshape),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
            
            // Add Icon Key
            Image(
                painter = painterResource(id = R.drawable.addplayer),
                contentDescription = stringResource(R.string.action_add),
                modifier = Modifier.size(24.dp), // Adjust size relative to background
                contentScale = ContentScale.Fit
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.label_no_set),
            style = MaterialTheme.typography.labelMedium.copy(
                color = Color.White.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun LineUpBottomBar(
    price: String,
    isJoined: Boolean,
    isOrganizer: Boolean,
    matchStatus: String? = null,
    isJoinEnabled: Boolean,
    isLoading: Boolean = false,
    onJoinClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isOrganizer && matchStatus?.lowercase() !in listOf("cancelled", "canceled")) {
                // Cancel Match Button
                OutlinedButton(
                    onClick = onCancelClick,
                    modifier = Modifier.weight(1f).height(56.dp),
                    enabled = !isLoading,
                    border = BorderStroke(1.dp, Color(0xFFFF5252)),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF5252))
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel_match_exclamation),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFFFF5252)
                    )
                }
            }

            if (matchStatus?.lowercase() !in listOf("cancelled", "canceled")) {
                // Join Match Button
                Button(
                    onClick = onJoinClick,
                    modifier = Modifier.weight(1f).height(56.dp),
                    enabled = isJoinEnabled && !isJoined && !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        disabledContainerColor = if (isJoined) Color.Gray else Color(0xFF8E8E93).copy(alpha = 0.8f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isLoading && !isOrganizer) { // Only show loader here if not organizer, simplified
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (isJoined) stringResource(R.string.action_joined_match_exclamation) else stringResource(R.string.action_join_match_exclamation),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (isJoined) Color.White else Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CancelMatchConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    ConfirmationDialog(
        onDismissRequest = onDismiss,
        imageRes = R.drawable.facelogout,
        title = stringResource(R.string.dialog_cancel_match_title),
        description = stringResource(R.string.dialog_cancel_match_desc),
        primaryButtonText = stringResource(R.string.dialog_cancel_match_primary),
        onPrimaryClick = onConfirm,
        secondaryButtonText = stringResource(R.string.dialog_cancel_match_secondary),
        onSecondaryClick = onDismiss
    )
}

//@Preview(showBackground = true)
//@Composable
//fun PreviewLineUp() {
//    MaterialTheme {
//        // ViewModel will fail in preview if not mocked, but this fixes the signature mismatch
//        // ideally we separate stateful/stateless, but for quick fix:
//        // logic relying on hiltViewModel() will crash preview rendering,
//        // but 'Preview' breakage is better than 'Build' breakage.
//        // Actually, to avoid build error we just need the arg.
//        // To avoid render error we'd need more work.
//        // LineUpScreen(matchId = "1", onBackClick = {})
//        // Commenting out the preview body or removing preview might be safer if we don't refactor.
//        // But user didn't ask to delete it. I'll just fix signature.
//        try {
//             LineUpScreen(matchId = "1", onBackClick = {})
//        } catch (e: Exception) {
//            Text("Preview unavailable due to Hilt dependency")
//        }
//    }
//}

@Composable
fun JoinMatchConfirmationDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                // Close Button
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.Gray
                    )
                }

                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // 1. Title
                    Text(
                        text = "Confirm Join Match",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // 2. Animation
                    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.footballplayer))
                    val progress by animateLottieCompositionAsState(
                        composition = composition,
                        iterations = LottieConstants.IterateForever
                    )
                    LottieAnimation(
                        composition = composition,
                        progress = { progress },
                        modifier = Modifier.size(150.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // 3. Message
                    Text(
                        text = "Are you sure you want to join this match?",
                        fontSize = 16.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // 4. Primary Button
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = "Confirm",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // 5. Secondary Button
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, PrimaryBlue),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryBlue)
                    ) {
                        Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
