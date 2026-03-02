package com.moveup.semicolonltd.presentation.add_match

import CompactTimeInputScreen
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material.icons.filled.AccountBalance
import com.moveup.semicolonltd.R
import com.maxkeppeker.sheets.core.models.base.rememberUseCaseState
import com.maxkeppeler.sheets.calendar.CalendarDialog
import com.maxkeppeler.sheets.calendar.models.CalendarConfig
import com.maxkeppeler.sheets.calendar.models.CalendarSelection
import com.maxkeppeler.sheets.calendar.models.CalendarStyle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.moveup.semicolonltd.domain.validation.requiredValidator
import java.time.LocalTime
import java.util.Locale

// --- Colors & Data ---
val BrandBlue = Color(0xFF007AFF)
val LightGrayBg = Color(0xFFF5F5F5)
val TextGray = Color(0xFF6B7280)
val BorderGray = Color(0xFFE5E7EB)
val VisaBlue = Color(0xFF0085C4) // Specific blue for Visa screen
val LineGray = Color(0xFFE0E0E0)
val StepGray = Color(0xFFE0E0E0)
// Holds all the data for the form
data class MatchFormData(
    val location: String = "",
    val locationName: String = "",
    val locationAddress: String = "", // Added for persistence
    val locationDistance: Double? = null, // Added for persistence
    val date: String = "",
    val startTime: String = "08:00 PM",
    val endTime: String = "09:00 PM",
    val title: String = "",
    val description: String = "",
    val gameType: String = "5 a side",
    val isPrivate: Boolean = false,
    val gender: String = "co_ed",
    val price: String = "10",
    val currency: String = "EGP",
    val paidOnline: Boolean = true,
    val refundEnabled: Boolean = false,
    // Validation Errors
    val titleError: String? = null,
    val descriptionError: String? = null
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNewMatchScreen(
    viewModel: AddNewMatchViewModel = androidx.hilt.navigation.compose.hiltViewModel(),
    onBackClick: () -> Unit = {},
    onMatchCreated: () -> Unit = {},
    onAddPlaygroundClick: () -> Unit = {},
    onViewMatch: (String) -> Unit = {}
) {
    var currentStep by remember { mutableIntStateOf(-1) } // -1=StripeGate, 0=Intro, 1-4=Steps, 5=Success
    var formData by remember { mutableStateOf(MatchFormData()) }
    var createdMatchId by remember { mutableStateOf("") }
    var errorDialogMessage by remember { mutableStateOf<String?>(null) }
    val nearbyPlaygroundsState by viewModel.nearbyPlaygroundsState.collectAsState()
    val searchPlaygroundsState by viewModel.searchPlaygroundsState.collectAsState()
    val selectedPlaygroundDetails by viewModel.selectedPlaygroundDetails.collectAsState()
    val createMatchState by viewModel.createMatchState.collectAsState()
    val stripeConnectStatus by viewModel.stripeConnectStatus.collectAsState()
    val onboardingUrl by viewModel.onboardingUrl.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Open Stripe onboarding URL in Chrome Custom Tabs when ready
    LaunchedEffect(onboardingUrl) {
        val url = onboardingUrl
        if (url == null || url.isEmpty()) return@LaunchedEffect
        if (url.startsWith("ERROR:")) {
            snackbarHostState.showSnackbar(url.removePrefix("ERROR:"))
            viewModel.clearOnboardingUrl()
        } else {
            val intent = androidx.browser.customtabs.CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            intent.launchUrl(context, android.net.Uri.parse(url))
            viewModel.clearOnboardingUrl()
        }
    }

    // If stripe is already active, skip the gate and go straight to intro
    LaunchedEffect(stripeConnectStatus) {
        if (stripeConnectStatus == true && currentStep == 0) {
            currentStep = -1
        }
    }

    // Error dialog
    errorDialogMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { errorDialogMessage = null },
            title = {
                Text(
                    text = "Failed to Create Match",
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            },
            text = {
                Text(
                    text = message,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { errorDialogMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                ) {
                    Text("OK", color = Color.White)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Observe create match state
    LaunchedEffect(createMatchState) {
        when (val state = createMatchState) {
            is com.moveup.semicolonltd.presentation.home.UiState.Success -> {
                // Match created successfully, capture ID and go to success screen
                createdMatchId = state.data?.id?.toString() ?: ""
                currentStep = 5
                viewModel.resetCreateMatchState()
            }
            is com.moveup.semicolonltd.presentation.home.UiState.Error -> {
                // Show error dialog
                errorDialogMessage = state.message
                viewModel.resetCreateMatchState()
            }
            else -> { /* Loading or null - do nothing */ }
        }
    }

    val isNextEnabled = remember(currentStep, formData) {
        when (currentStep) {
            1 -> formData.location.isNotBlank()
            2 -> {
                if (formData.date.isBlank()) false
                else {
                    try {
                        val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH)
                        val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
                        val selectedDate = LocalDate.parse(formData.date, dateFormatter)
                        val startTime = LocalTime.parse(formData.startTime, timeFormatter)
                        val endTime = LocalTime.parse(formData.endTime, timeFormatter)
                        val now = java.time.LocalDateTime.now()
                        val selectedDateTime = java.time.LocalDateTime.of(selectedDate, startTime)
                        
                        var valid = true
                        
                        // Rule: Must be at least 25 hours from now
                        if (java.time.Duration.between(now, selectedDateTime).toHours() < 25) {
                            valid = false
                        }
                        
                        if (valid && !endTime.isAfter(startTime)) valid = false
                        valid
                    } catch (e: Exception) {
                        true
                    }
                }
            }
            3 -> requiredValidator(formData.title) && requiredValidator(formData.description)
            4 -> formData.price.isNotBlank()
            else -> true
        }
    }

    Scaffold(
        modifier = Modifier.background(Color.White),
        contentColor = Color.White,
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (currentStep in 0..4) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White// custom dark
                    ),
                    title = { Text("Add New Match",       color = Color.Black ,         style = MaterialTheme.typography.titleMedium,
                    )                    },
                    navigationIcon = {
                        IconButton(onClick = { 
                            if (currentStep > 1) {
                                currentStep--
                            } else {
                                onBackClick()
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (currentStep in -1..4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (currentStep > 1) {
                         androidx.compose.material3.OutlinedButton(
                            onClick = { currentStep-- },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(8.dp),
                            enabled = createMatchState !is com.moveup.semicolonltd.presentation.home.UiState.Loading,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandBlue)
                        ) {
                            Text("Previous", style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Button(
                        onClick = { 
                            var isValidStep = true
                            
                            when (currentStep) {
                                1 -> { // Step 1: Where
                                    if (formData.location.isBlank()) {
                                        isValidStep = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Please select a playground")
                                        }
                                    }
                                }
                                2 -> { // Step 2: When
                                    if (formData.date.isBlank()) {
                                        isValidStep = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Please select a date")
                                        }
                                    } else {
                                        // Time Validation
                                        try {
                                            val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH)
                                            val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
                                            
                                            val selectedDate = LocalDate.parse(formData.date, dateFormatter)
                                            val startTime = LocalTime.parse(formData.startTime, timeFormatter)
                                            val endTime = LocalTime.parse(formData.endTime, timeFormatter)
                                            val now = java.time.LocalDateTime.now()
                                            val selectedDateTime = java.time.LocalDateTime.of(selectedDate, startTime)

                                            if (java.time.Duration.between(now, selectedDateTime).toHours() < 25) {
                                                isValidStep = false
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Start time must be at least 25 hours from now")
                                                }
                                            }

                                            if (isValidStep && !endTime.isAfter(startTime)) {
                                                isValidStep = false
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("End time must be after start time")
                                                }
                                            }
                                        } catch (e: Exception) {
                                            // Fallback if parsing fails
                                        }
                                    }
                                }
                                3 -> { // Step 3: Settings
                                    val isTitleValid = requiredValidator(formData.title)
                                    val isDescValid = requiredValidator(formData.description)
                                    
                                    if (!isTitleValid || !isDescValid) {
                                        isValidStep = false
                                        formData = formData.copy(
                                            titleError = if (!isTitleValid) "Title is required" else null,
                                            descriptionError = if (!isDescValid) "Description is required" else null
                                        )
                                    }
                                }
                                4 -> { // Step 4: Payment (Submission)
                                    if (formData.price.isBlank()) {
                                        isValidStep = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Please enter a price")
                                        }
                                    } else {
                                         // Submit match creation
                                        val playersPerSide = formData.gameType.split(" ").firstOrNull()?.toIntOrNull() ?: 11
                                        
                                        viewModel.createMatch(
                                            playgroundId = formData.location, 
                                            date = formData.date,
                                            playersPerSide = playersPerSide,
                                            startTime = formData.startTime,
                                            endTime = formData.endTime,
                                            price = formData.price,
                                            currency = "EGP",
                                            gender = formData.gender,
                                            name = formData.title,
                                            paidOnline = 1, // Enforced Paid Online
                                            refund = if (formData.refundEnabled) 1 else 0,
                                            about = formData.description
                                        )
                                    }
                                }
                            }

                            if (isValidStep && currentStep < 4) {
                                currentStep++
                            }
                        },
                        enabled = isNextEnabled && createMatchState !is com.moveup.semicolonltd.presentation.home.UiState.Loading,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandBlue,
                            disabledContainerColor = Color(0xFF9E9E9E),
                            disabledContentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (createMatchState is com.moveup.semicolonltd.presentation.home.UiState.Loading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Text(
                                if (currentStep == 4) "Create" else "Next",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Show Stepper only on form steps
            if (currentStep in 1..4) {
                Stepper(currentStep) { step ->
                    currentStep = step
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            // Content Switcher
            Box(modifier = Modifier.weight(1f)) {
                when (currentStep) {
                    -1 -> IntroStep()
                    0 -> StripeConnectGate(
                        isLoading = stripeConnectStatus == null,
                        isConnectLoading = onboardingUrl == "",
                        onConnectClick = { viewModel.fetchOnboardingUrl() },
                        onNextClick = { currentStep = 0 },
                        onBackClick = onBackClick
                    )
                    1 -> Step1Where(

                        data = formData, 
                        nearbyUiState = nearbyPlaygroundsState,
                        searchUiState = searchPlaygroundsState,
                        onSearch = viewModel::searchPlaygrounds,
                        onUpdate = { id, name, address, distance -> // Accept all 4 params
                            formData = formData.copy(
                                location = id, 
                                locationName = name,
                                locationAddress = address,
                                locationDistance = distance
                            )
                            viewModel.fetchPlaygroundDetails(id)
                        },
                        onAddPlaygroundClick = onAddPlaygroundClick
                    )
                    2 -> Step2When(formData) { formData = it }
                    3 -> Step3Settings(
                        data = formData,
                        playgroundDetails = selectedPlaygroundDetails,
                        onUpdate = { formData = it }
                    )
                    4 -> Step4Payment(formData) { formData = it }
                    5 -> SuccessStep(
                        matchId = createdMatchId,
                        onViewMatch = { matchId ->
                            if (matchId.isNotBlank()) onViewMatch(matchId)
                            else onMatchCreated()
                        },
                        onAddAnother = {
                            currentStep = 0
                            formData = MatchFormData()
                        }
                    )
                }
            }
        }
    }
}

// --- Components ---
@Composable
fun Stepper(currentStep: Int, onStepClick: (Int) -> Unit) {
    val steps = listOf("Where", "When", "Settings", "Payment")

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        steps.forEachIndexed { index, title ->
            val stepNumber = index + 1
            val isActive = stepNumber <= currentStep
            val isLast = index == steps.size - 1

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = stepNumber < currentStep) { onStepClick(stepNumber) } // Only allow going back
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Left Line (except for first item)
                    if (index > 0) {
                        Divider(
                            color = if (isActive) BrandBlue else LineGray,
                            thickness = 2.dp,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    // Circle
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isActive) BrandBlue else Color.White)
                            .border(
                                width = if (isActive) 0.dp else 1.dp,
                                color = if (isActive) Color.Transparent else LineGray,
                                shape = CircleShape
                            )
                    ) {
                        Text(
                            text = stepNumber.toString(),
                            color = if (isActive) Color.White else TextGray,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Right Line (except for last item)
                    if (!isLast) {
                        Divider(
                            color = if (stepNumber < currentStep) VisaBlue else LineGray,
                            thickness = 2.dp,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Step Title
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = if (isActive) VisaBlue else TextGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}
@Composable
fun WizardStepper(currentStep: Int) {
    val steps = listOf("Where", "When", "Settings", "Payment")
    val activeColor = Color(0xFF007AFF) // Brand Blue
    val inactiveColor = Color.LightGray.copy(alpha = 0.5f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // 1. The Track: Circles and Connecting Lines
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            steps.forEachIndexed { index, _ ->
                val stepNum = index + 1
                // A step is "active" (Blue) if we are on it or passed it
                val isDotActive = stepNum <= currentStep

                // 1. Draw the Circle
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (isDotActive) activeColor else inactiveColor)
                ) {
                    Text(
                        text = stepNum.toString(),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                // 2. Draw the Line (Only if it's NOT the last step)
                if (index < steps.size - 1) {
                    // The line is active if the *next* step has been reached
                    val isLineActive = stepNum < currentStep

                    Spacer(
                        modifier = Modifier
                            .weight(1f) // This forces the line to fill available space
                            .height(2.dp) // Thickness of the line
                            .padding(horizontal = 2.dp) // Small gap so it doesn't touch the circle
                            .background(if (isLineActive) activeColor else inactiveColor)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 2. The Labels Row
        // We use SpaceBetween to align them under the circles
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            steps.forEachIndexed { index, label ->
                val isActive = (index + 1) <= currentStep

                // We wrap Text in a Box with fixed width to ensure center alignment
                // matches the circle's center roughly
                Box(
                    modifier = Modifier.width(60.dp), // slightly larger than circle (32.dp)
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isActive) activeColor else Color.Gray,
                        maxLines = 1,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}
@Composable
fun NoResultsText() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No results found. Try Adding\na Playgrounds",
            color = Color.Black,
            fontSize = 24.sp,           // Adjust size to match your screen needs
            fontWeight = FontWeight.Bold, // Matches the heavy weight in your image
            textAlign = TextAlign.Center, // Centers both lines of text
            lineHeight = 32.sp           // Adjusts the vertical gap between lines
        )
    }
}
// --- Step 0: Intro ---
@Composable
fun IntroStep() {
    // Lottie Animation
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.footballplayer) // Change to your Lottie JSON file name
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Lottie Animation instead of Icon
        LottieAnimation(
            composition = composition,
            iterations = LottieConstants.IterateForever,
            modifier = Modifier.size(200.dp)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            "How Match Creation Works?",
            style = MaterialTheme.typography.titleLarge,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "You set the match preferences, and players will be able to join based on availability. Once confirmed, your match becomes visible to all players.",
            textAlign = TextAlign.Center,
            color = Color.Gray,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// --- Step 1: Where ---
@Composable
fun Step1Where(
    data: MatchFormData, 
    nearbyUiState: com.moveup.semicolonltd.presentation.home.UiState<List<com.moveup.semicolonltd.domain.model.Playground>>,
    searchUiState: com.moveup.semicolonltd.presentation.home.UiState<com.moveup.semicolonltd.domain.model.PaginatedPlaygrounds>,
    onSearch: (String) -> Unit,
    onUpdate: (String, String, String, Double?) -> Unit, // Updated to pass ID, Name, Address, Distance
    onAddPlaygroundClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    
    // Sample locations wrapper
    data class LocationItem(val id: String, val name: String, val description: String, val distance: Double?)
    
    val allLocations: List<LocationItem> = when(nearbyUiState) { 
         is com.moveup.semicolonltd.presentation.home.UiState.Success -> nearbyUiState.data.map { LocationItem(it.id.toString(), it.name, it.address, it.distance) }
         else -> emptyList()
    }
    
    // Trigger search when query changes
    androidx.compose.runtime.LaunchedEffect(searchQuery) {
        if (searchQuery.isNotBlank()) {
            onSearch(searchQuery)
        }
    }

    // Determine what to show
    val displayedLocations = if (searchQuery.isEmpty()) {
        // Check if the currently selected playground (if any) is in the nearby list
        val isPlaygroundSelectedAndNotInNearby = data.location.isNotBlank() && allLocations.none { it.id == data.location }
        
        if (isPlaygroundSelectedAndNotInNearby) {
            // If selected item is NOT in nearby list (e.g. from search), add it to the top
            val selectedItem = LocationItem(data.location, data.locationName, data.locationAddress, data.locationDistance)
            listOf(selectedItem) + allLocations
        } else {
            allLocations
        }
    } else {
        when (searchUiState) {
            is com.moveup.semicolonltd.presentation.home.UiState.Success -> {
                searchUiState.data.playgrounds.map { LocationItem(it.id.toString(), it.name, it.address, it.distance) }
            }
             is com.moveup.semicolonltd.presentation.home.UiState.Loading -> {
                 emptyList() 
             }
            else -> emptyList()
        }
    }
    
    val showNoResults = searchQuery.isNotEmpty() && 
        (searchUiState is com.moveup.semicolonltd.presentation.home.UiState.Success && searchUiState.data.playgrounds.isEmpty() ||
         searchUiState is com.moveup.semicolonltd.presentation.home.UiState.Error)

    Column(modifier = Modifier.padding(16.dp)) {
        // Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { 
                Text(
                    text = "Search...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                ) 
            },
            leadingIcon = { 
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) 
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color.Transparent,
                focusedBorderColor = BrandBlue,
                unfocusedContainerColor = LightGrayBg,
                focusedContainerColor = LightGrayBg
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Display results
        when {
            searchUiState is com.moveup.semicolonltd.presentation.home.UiState.Loading && searchQuery.isNotBlank() -> {
                repeat(3) {
                    SearchItemShimmer()
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            showNoResults -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Transparent),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val composition by rememberLottieComposition(
                        LottieCompositionSpec.RawRes(R.raw.lottie_continue_to_login)
                    )
                    val progress by animateLottieCompositionAsState(
                        composition = composition,
                        iterations = LottieConstants.IterateForever,
                        isPlaying = true,
                        speed = 1f,
                        restartOnPlay = false
                    )

                    LottieAnimation(
                        composition = composition,
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(top = 64.dp)
                    )
                    NoResultsText()
                    Button(
                        onClick = onAddPlaygroundClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(56.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 24.dp, vertical = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Start Adding Playground",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Arrow Forward",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 80.dp)
                ) {
                    items(displayedLocations.size) { index ->
                        val location = displayedLocations[index]
                        val isSelected = data.location == location.id
                        
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp, end = 10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) BrandBlue else Color.Transparent)
                                    .clickable { 
                                        if (isSelected) {
                                             onUpdate("", "", "", null)
                                        } else {
                                             onUpdate(location.id, location.name, location.description, location.distance)
                                             searchQuery = "" // Clear search after selection
                                        }
                                    }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Icon
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else BrandBlue,
                                    modifier = Modifier.size(24.dp)
                                )
                                
                                Spacer(modifier = Modifier.width(16.dp))
                                
                                // Text Info
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = location.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color.Black
                                    )
                                    Text(
                                        text = location.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color.Gray,
                                        maxLines = 1
                                    )
                                }
                                
                                // Distance & Arrow
                                if (location.distance != null) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${String.format(java.util.Locale.US, "%.1f", location.distance)} KM",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else BrandBlue
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else Color.LightGray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            
                            // Yellow Badge Overlay for Selected Item
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .align(Alignment.TopEnd)
                                        // Removed offset to keep it inside bounds, margin on card provides the overlap effect
                                        .size(24.dp)
                                        .background(Color(0xFFFFC107), CircleShape) // Yellow
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        
                        if (!isSelected) {
                             HorizontalDivider(color = LineGray, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchItemShimmer() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        com.moveup.semicolonltd.presentation.common.ShimmerBox(modifier = Modifier.size(24.dp).clip(CircleShape))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            com.moveup.semicolonltd.presentation.common.ShimmerBox(modifier = Modifier.width(150.dp).height(20.dp).clip(RoundedCornerShape(4.dp)))
            Spacer(modifier = Modifier.height(4.dp))
            com.moveup.semicolonltd.presentation.common.ShimmerBox(modifier = Modifier.width(100.dp).height(12.dp).clip(RoundedCornerShape(4.dp)))
        }
        com.moveup.semicolonltd.presentation.common.ShimmerBox(modifier = Modifier.size(24.dp).clip(CircleShape))
    }
}

// --- Step 2: When ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step2When(data: MatchFormData, onUpdate: (MatchFormData) -> Unit) {
    // State for calendar dialog
    val calendarState = rememberUseCaseState()
    var selectedDate by remember { mutableStateOf<LocalDate?>(null) }
    
    // Date formatter
    val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
    
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Select Date", fontWeight = FontWeight.Normal, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = selectedDate?.format(dateFormatter) ?: data.date.ifEmpty { "Select Date" },
            onValueChange = {},
            readOnly = true,
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.clip_path_group__9_),
                    contentDescription = null
                )
            },
            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { calendarState.show() },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.Black,
                disabledBorderColor = Color.LightGray.copy(alpha = 0.5f),
                disabledLeadingIconColor = BrandBlue,
                disabledTrailingIconColor = Color.Gray
            ),
            enabled = false
        )

        Spacer(modifier = Modifier.height(24.dp))
        
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start Time", fontWeight = FontWeight.Normal, color = Color.Black)
            Spacer(Modifier.height(12.dp))
            
            // Parse current start time to extract hour and minute
            val startTimeParts = data.startTime.split(":")
            val startHour = startTimeParts.getOrNull(0)?.trim()?.toIntOrNull() ?: 12
            val startMinute = startTimeParts.getOrNull(1)?.trim()?.split(" ")?.getOrNull(0)?.toIntOrNull() ?: 0
            val startPeriod = if (data.startTime.contains("PM", ignoreCase = true)) "PM" else "AM"
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CompactTimeInputScreen(
                    time = data.startTime,
                    onTimeChange = { onUpdate(data.copy(startTime = it)) },
                    onHourIncrement = {
                        val newHour = if (startHour >= 12) 1 else startHour + 1
                        onUpdate(data.copy(startTime = String.format("%02d:%02d %s", newHour, startMinute, startPeriod)))
                    },
                    onHourDecrement = {
                        val newHour = if (startHour <= 1) 12 else startHour - 1
                        onUpdate(data.copy(startTime = String.format("%02d:%02d %s", newHour, startMinute, startPeriod)))
                    },
                    onMinuteIncrement = {
                        val newMinute = (startMinute + 5) % 60
                        onUpdate(data.copy(startTime = String.format("%02d:%02d %s", startHour, newMinute, startPeriod)))
                    },
                    onMinuteDecrement = {
                        val newMinute = if (startMinute < 5) 55 else startMinute - 5
                        onUpdate(data.copy(startTime = String.format("%02d:%02d %s", startHour, newMinute, startPeriod)))
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Text("End Time", fontWeight = FontWeight.Normal, color = Color.Black)
            Spacer(Modifier.height(12.dp))
            
            // Parse current end time to extract hour and minute
            val endTimeParts = data.endTime.split(":")
            val endHour = endTimeParts.getOrNull(0)?.trim()?.toIntOrNull() ?: 12
            val endMinute = endTimeParts.getOrNull(1)?.trim()?.split(" ")?.getOrNull(0)?.toIntOrNull() ?: 0
            val endPeriod = if (data.endTime.contains("PM", ignoreCase = true)) "PM" else "AM"
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CompactTimeInputScreen(
                    time = data.endTime,
                    onTimeChange = { onUpdate(data.copy(endTime = it)) },
                    onHourIncrement = {
                        val newHour = if (endHour >= 12) 1 else endHour + 1
                        onUpdate(data.copy(endTime = String.format("%02d:%02d %s", newHour, endMinute, endPeriod)))
                    },
                    onHourDecrement = {
                        val newHour = if (endHour <= 1) 12 else endHour - 1
                        onUpdate(data.copy(endTime = String.format("%02d:%02d %s", newHour, endMinute, endPeriod)))
                    },
                    onMinuteIncrement = {
                        val newMinute = (endMinute + 5) % 60
                        onUpdate(data.copy(endTime = String.format("%02d:%02d %s", endHour, newMinute, endPeriod)))
                    },
                    onMinuteDecrement = {
                        val newMinute = if (endMinute < 5) 55 else endMinute - 5
                        onUpdate(data.copy(endTime = String.format("%02d:%02d %s", endHour, newMinute, endPeriod)))
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Calculate Duration
            val durationText = remember(data.startTime, data.endTime) {
                try {
                    val formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
                    val start = LocalTime.parse(data.startTime, formatter)
                    val end = LocalTime.parse(data.endTime, formatter)
                    
                    val durationMinutes = if (end.isAfter(start)) {
                        java.time.Duration.between(start, end).toMinutes()
                    } else {
                        // Assume next day if end time is before start time (or 0 if equal/invalid in this context)
                        java.time.Duration.between(start, end.plusHours(24)).toMinutes() 
                        // Note: Validation logic elsewhere might block this, but for display let's show calculated diff
                    }

                    val hours = durationMinutes / 60
                    val minutes = durationMinutes % 60
                    
                    val hourString = if (hours > 0) "$hours Hour${if (hours > 1) "s" else ""}" else ""
                    val minuteString = if (minutes > 0) "$minutes Minute${if (minutes > 1) "s" else ""}" else ""
                    
                    val result = listOf(hourString, minuteString).filter { it.isNotEmpty() }.joinToString(" ")
                    if (result.isNotEmpty()) "The duration of the game is $result" else "The duration of the game is 0 Minutes"
                } catch (e: Exception) {
                    "The duration of the game is --"
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = Icons.Default.Info, 
                    contentDescription = null,
                    tint = Color(0xFFB00020),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = durationText,
                    color = Color.Gray,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
    // Calendar Dialog with custom colors
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = BrandBlue,
            onPrimary = Color.White,
            primaryContainer = BrandBlue.copy(alpha = 0.1f),
            onPrimaryContainer = BrandBlue,
            secondary = BrandBlue,
            onSecondary = Color.White,
            tertiary = BrandBlue,
            surface = Color.White,
            onSurface = Color.Black,
            surfaceVariant = Color.LightGray.copy(alpha = 0.1f),
            onSurfaceVariant = BrandBlue
        )
    ) {
        CalendarDialog(
            state = calendarState,
            config = CalendarConfig(
                yearSelection = true,
                monthSelection = true,
                style = CalendarStyle.MONTH,
                boundary = LocalDate.now().plusDays(1)..LocalDate.now().plusYears(10)
            ),
            selection = CalendarSelection.Date { date ->
                selectedDate = date
                onUpdate(data.copy(date = date.format(dateFormatter)))
            }
        )
    }
}

@Composable
fun TimePickerRow(time: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        Box(
            modifier = Modifier
                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) { Text(" | ", color = Color.Transparent, fontWeight = FontWeight.Normal) /* Placeholder for hour input */ }
        
        Text(" : ", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
        
        Box(
            modifier = Modifier
                .background(Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) { Text("00", fontWeight = FontWeight.Normal) }

        Spacer(modifier = Modifier.width(16.dp))
        
        // AM/PM Toggle
        Row(modifier = Modifier.border(1.dp, Color.LightGray, RoundedCornerShape(4.dp))) {
            Box(modifier = Modifier
                .background(BrandBlue)
                .padding(8.dp)) { Text("AM", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Normal) }
            Box(modifier = Modifier.padding(8.dp)) { Text("PM", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Normal) }
        }
    }
}
@Composable
fun ArrowButtons(onIncrement: () -> Unit, onDecrement: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onIncrement, modifier = Modifier.size(40.dp)) {
            Icon(Icons.Default.KeyboardArrowUp, tint = Color.Black, contentDescription = null, modifier = Modifier.size(48.dp))
        }
        IconButton(onClick = onDecrement, modifier = Modifier.size(40.dp)) {
            Icon(Icons.Default.KeyboardArrowDown,  tint = Color.Black,contentDescription = null, modifier = Modifier.size(48.dp))
        }
    }
}
// --- Step 3: Settings ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step3Settings(
    data: MatchFormData, 
    playgroundDetails: com.moveup.semicolonltd.presentation.home.UiState<com.moveup.semicolonltd.domain.model.Playground>?,
    onUpdate: (MatchFormData) -> Unit
) {
    Column(modifier = Modifier
        .padding(16.dp)
        .verticalScroll(rememberScrollState())) {
        
        InputGroup(
            label = "Title", 
            value = data.title,
            hint = "Enter the title of your match...",
            isError = data.titleError != null,
            errorMessage = data.titleError,
            onValueChange = { 
                val isValid = requiredValidator(it)
                onUpdate(data.copy(
                    title = it, 
                    titleError = if (isValid) null else "Title is required"
                )) 
            }
        )
        InputGroup(
            label = "Description", 
            value = data.description,
            hint = "Fill in the match details below...",
            lines = 3,
            isError = data.descriptionError != null,
            errorMessage = data.descriptionError,
            onValueChange = { 
                val isValid = requiredValidator(it)
                onUpdate(data.copy(
                    description = it,
                    descriptionError = if (isValid) null else "Description is required"
                )) 
            }
        )

        var showSlotsSheet by remember { mutableStateOf(false) }
        val sheetState = rememberModalBottomSheetState()
        
        // Extract slots from playground details
        val slots = (playgroundDetails as? com.moveup.semicolonltd.presentation.home.UiState.Success)?.data?.slots ?: emptyList()

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = data.gameType,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                enabled = false,
                trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Color.Black,
                    disabledBorderColor = Color.LightGray.copy(alpha = 0.5f),
                    disabledTrailingIconColor = Color.Gray,
                    disabledContainerColor = Color.White
                )
            )
            // Clickable overlay
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showSlotsSheet = true }
            )
        }

        if (showSlotsSheet) {
            ModalBottomSheet(
                onDismissRequest = { showSlotsSheet = false },
                sheetState = sheetState,
                containerColor = Color.White
            ) {
                SlotsBottomSheet(
                    slots = slots,
                    selectedSlot = data.gameType,
                    onSlotSelected = { slot ->
                        onUpdate(data.copy(gameType = slot))
                        showSlotsSheet = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        Text(color = Color.Black,text="Gender Options", fontWeight = FontWeight.Normal)
        
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RadioButtonOption(selected = data.gender == "co_ed", label = "Co-ed", onClick = { onUpdate(data.copy(gender = "co_ed")) })
            Spacer(modifier = Modifier.weight(1f))
            RadioButtonOption(selected = data.gender == "male", label = "Men", onClick = { onUpdate(data.copy(gender = "male")) })
        }
        RadioButtonOption(selected = data.gender == "female", label = "Women", onClick = { onUpdate(data.copy(gender = "female")) })
    }
}

@Composable
fun InputGroup(
    label: String, 
    value: String, 
    hint: String = "", 
    lines: Int = 1, 
    isError: Boolean = false,
    errorMessage: String? = null,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(color = Color.Black, text = label, fontWeight = FontWeight.Normal)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            minLines = lines,
            maxLines = lines,
            isError = isError,
            placeholder = { 
                if (hint.isNotEmpty()) {
                    Text(text = hint, color = Color.Gray)
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun RadioButtonOption(selected: Boolean, label: String, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onClick() }) {
        RadioButton(selected = selected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = BrandBlue))
        Text(color = Color.Black,text=label, fontWeight = FontWeight.Normal)
    }
}

// --- Step 4: Payment ---
@Composable
fun Step4Payment(data: MatchFormData, onUpdate: (MatchFormData) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Payment Options", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(12.dp))
        
        RadioButtonOption(
            selected = true, 
            label = "Paid Online", 
            onClick = { /* No-op, forced selection */ }
        )
        // Pay at Venue option removed as per requirement
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(modifier = Modifier.weight(0.6f)) {
                Text("Price Per Player", fontWeight = FontWeight.Normal, color =Color.Black )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = data.price,
                    onValueChange = { onUpdate(data.copy(price = it)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp)
                )
            }
            Column(modifier = Modifier.weight(0.4f)) {
                Text("Currency", fontWeight = FontWeight.Normal, color =Color.Black)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = "EGP", // Hardcoded constant
                    onValueChange = {},
                    readOnly = true,
                    enabled = false, // Not clickable/focusable
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color.Black,
                        disabledBorderColor = Color.LightGray.copy(alpha = 0.5f),
                        disabledContainerColor = Color.White
                    )
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        Text("You will receive 9.37 per player in your payout", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Normal)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = data.refundEnabled,
                onCheckedChange = { onUpdate(data.copy(refundEnabled = it)) },
                colors = CheckboxDefaults.colors(checkedColor = BrandBlue)
            )
            Text("Refund if the game is Cancelled", fontWeight = FontWeight.Normal, color =Color.Black)
        }
    }
}

// --- Step 5: Success ---
@Composable
fun SuccessStep(
    matchId: String,
    onViewMatch: (String) -> Unit,
    onAddAnother: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Success!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Your match has been created successfully!",
            textAlign = TextAlign.Center,
            color = Color.Gray,
            fontWeight = FontWeight.Normal
        )
        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { onViewMatch(matchId) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(color = Color.White, text = "View Match", fontWeight = FontWeight.Normal)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onAddAnother,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Add Another Match", color = BrandBlue, fontWeight = FontWeight.Normal)
        }
    }
}

@Composable
fun SlotsBottomSheet(
    slots: List<String>,
    selectedSlot: String,
    onSlotSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "Select Game Type",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        if (slots.isEmpty()) {
            Text(
                text = "No specific game types available for this playground. Please use default.",
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            val defaults = listOf("5 a side", "7 a side", "11 a side")
            defaults.forEach { slot ->
                SlotItem(
                    label = slot,
                    isSelected = selectedSlot == slot,
                    onClick = { onSlotSelected(slot) }
                )
            }
        } else {
            androidx.compose.foundation.lazy.LazyColumn {
                items(slots.size) { index ->
                    val slot = slots[index]
                    val label = if (slot.contains("side", ignoreCase = true)) slot else "$slot a side"
                    SlotItem(
                        label = label,
                        isSelected = selectedSlot == label,
                        onClick = { onSlotSelected(label) }
                    )
                }
            }
        }
    }
}

@Composable
fun SlotItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (isSelected) BrandBlue else Color.Black,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
             modifier = Modifier.weight(1f)
        )
        if (isSelected) {
            Icon(Icons.Default.Check, contentDescription = null, tint = BrandBlue)
        }
    }
}

// ─────────────────────────────────────────────
// Stripe Connect Gate (step = -1)
// Shown when stripe status is NOT active
// ─────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StripeConnectGate(
    isLoading: Boolean,
    isConnectLoading: Boolean = false,
    onConnectClick: () -> Unit,
    onNextClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val bgColor = Color(0xFFF9F9F9)
    val blue = Color(0xFF007AFF)


        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        )
        {
            Spacer(modifier = Modifier.height(40.dp))

            if (isLoading) {
                // Shimmer placeholder that mirrors the real card shape
                val shimmerColors = listOf(
                    Color(0xFFE0E0E0),
                    Color(0xFFF5F5F5),
                    Color(0xFFE0E0E0)
                )
                val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "shimmer")
                val translateAnim by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1000f,
                    animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                        animation = androidx.compose.animation.core.tween(
                            durationMillis = 1200,
                            easing = androidx.compose.animation.core.FastOutSlowInEasing
                        )
                    ),
                    label = "shimmer_translate"
                )
                val shimmerBrush = Brush.linearGradient(
                    colors = shimmerColors,
                    start = Offset(translateAnim - 300f, 0f),
                    end = Offset(translateAnim, 0f)
                )

                // Card-shaped shimmer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(shimmerBrush)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Icon placeholder
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFCCCCCC))
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                // Title line
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.6f)
                                        .height(16.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFCCCCCC))
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                // Subtitle line 1
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFCCCCCC))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                // Subtitle line 2
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.7f)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFCCCCCC))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(28.dp))
                        // Button placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(45.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFCCCCCC))
                        )
                    }
                }
            } else {

                // ── Blue gradient card ───────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF007AFF), Color(0xFF4A90E2))
                            )
                        )
                ) {
                    // Decorative wave curves
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = Path()
                        for (i in 0..3) {
                            path.reset()
                            path.moveTo(0f, size.height - i * 20f)
                            path.cubicTo(
                                size.width * 0.2f, size.height - 100f - i * 30f,
                                size.width * 0.4f, size.height + 50f,
                                size.width * 0.6f, size.height
                            )
                            drawPath(
                                path = path,
                                color = Color.White.copy(alpha = 0.1f),
                                style = Stroke(width = 3f)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .fillMaxSize(),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            // Bank icon box
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalance,
                                    contentDescription = "Bank",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = "Connect your payout account",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Connect your Stripe account to receive your earnings securely",
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Connect button
                        OutlinedButton(
                            onClick = onConnectClick,
                            enabled = !isConnectLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(45.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color.White),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White,
                                containerColor = Color.Transparent
                            )
                        ) {
                            if (isConnectLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = "Connect Stripe",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }

                    }
                }
            }
        }
    
}

@Preview
@Composable
fun PreviewAddNewMatch() {

    AddNewMatchScreen()
}
