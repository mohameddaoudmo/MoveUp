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
import java.util.Locale
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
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
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.res.stringResource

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
    val playersPerSide: Int = 5,
    val isPrivate: Boolean = false,
    val gender: String = "co_ed",
    val price: String = "10.37",
    val receivedPrice: String = "10",
    val currency: String = "GBP",
    val paidOnline: Boolean = true,
    val refundEnabled: Boolean = false,
    // Validation Errors
    val titleError: String? = null,
    val descriptionError: String? = null
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddNewMatchScreen(
    duplicateId: String? = null,
    isEdit: Boolean = false,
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
    var searchQuery by remember { mutableStateOf("") }
    val nearbyPlaygroundsState by viewModel.nearbyPlaygroundsState.collectAsState()
    val searchPlaygroundsState by viewModel.searchPlaygroundsState.collectAsState()
    val selectedPlaygroundDetails by viewModel.selectedPlaygroundDetails.collectAsState()
    val createMatchState by viewModel.createMatchState.collectAsState()
    val feeRate by viewModel.feeRate.collectAsState()
    val stripeGateState by viewModel.stripeGateState.collectAsState()
    val onboardingUrl by viewModel.onboardingUrl.collectAsState()
    val loginLinkUrl by viewModel.loginLinkUrl.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val duplicateMatchState by viewModel.duplicateMatchState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val pullRefreshState = rememberPullToRefreshState()
LaunchedEffect(Unit) {
    viewModel.loadNearbyPlaygrounds()
    viewModel.loadStripeConnectStatus()
    viewModel.loadPlatformFees()
}
    // Handle duplication loading
    LaunchedEffect(duplicateId) {
        if (!duplicateId.isNullOrBlank()) {
            viewModel.loadMatchForDuplication(duplicateId)
        }
    }

    // Observe prefill data
    LaunchedEffect(duplicateMatchState) {
        duplicateMatchState?.let { match ->
            formData = formData.copy(
                location = match.playground?.id?.toString() ?: "",
                locationName = match.playground?.name ?: "",
                locationAddress = match.playground?.address ?: "",
                locationDistance = match.playground?.distance,
                // Date and Title are explicitly left blank per user request
                startTime = try {
                    val inputFormatter = DateTimeFormatter.ofPattern("HH:mm")
                    val outputFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
                    LocalTime.parse(match.startTime.take(5), inputFormatter).format(outputFormatter)
                } catch (e: Exception) { match.startTime },
                endTime = try {
                    val inputFormatter = DateTimeFormatter.ofPattern("HH:mm")
                    val outputFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
                    LocalTime.parse(match.endTime.take(5), inputFormatter).format(outputFormatter)
                } catch (e: Exception) { match.endTime },
                description = match.about ?: "",
                gameType = "${match.playersPerSide} a side",
                playersPerSide = match.playersPerSide,
                gender = match.gender ?: "co_ed",
                price = match.price,
                receivedPrice = match.price, // Matching received price with actual price for pre-fill
                currency = match.currency,
                paidOnline = match.paidOnline,
                refundEnabled = match.refund
            )
            
            // Advance to the first form step
            if (currentStep <= 0) {
                currentStep = 1
            }
            
            // Fetch playground details to ensure the map/details are ready
            if (match.playground?.id != null) {
                viewModel.fetchPlaygroundDetails(match.playground.id.toString())
            }
            
            // Clear the prefill state so we don't re-trigger on config changes
            viewModel.clearDuplicateMatchState()
        }
    }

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

    // Open manage account URL (pending / incomplete flow)
    LaunchedEffect(loginLinkUrl) {
        val url = loginLinkUrl
        if (url == null || url.isEmpty()) return@LaunchedEffect
        if (url.startsWith("ERROR:")) {
            snackbarHostState.showSnackbar(url.removePrefix("ERROR:"))
            viewModel.clearManageAccountUrl()
        } else {
            val intent = androidx.browser.customtabs.CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            intent.launchUrl(context, android.net.Uri.parse(url))
            viewModel.clearManageAccountUrl()
        }
    }

    // If stripe is already active, skip the gate and go straight to intro
    LaunchedEffect(stripeGateState) {
        if (stripeGateState is StripeGateState.Active && currentStep == 0) {
            currentStep = -1
        }
    }

    // Error dialog
    errorDialogMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { errorDialogMessage = null },
            title = {
                Text(
                    text = stringResource(R.string.title_failed_create_match),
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
                    Text(stringResource(R.string.action_ok), color = Color.White)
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
                        
                        // Rule: Must be at least 24 hours from now
                        if (java.time.Duration.between(now, selectedDateTime).toHours() < 24) {
                            valid = false
                        }
                        
                        if (valid && !endTime.isAfter(startTime)) valid = false
                        valid
                    } catch (e: Exception) {
                        false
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
            if (currentStep in -1..4) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor =          Color(0xFFF9F9F9)

                ),
                    title = {
                        Text(
                            stringResource(if (isEdit) R.string.title_edit_match else R.string.title_add_new_match),
                            color = Color.Black,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { 
                            if (currentStep > 1) {
                                currentStep--
                            } else {
                                onBackClick()
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    }
                )
            }
        },
        bottomBar = {
            val showManageAccount = currentStep == -1 &&
                (stripeGateState is StripeGateState.Pending || stripeGateState is StripeGateState.Incomplete)
            val hideBottomBarForStripeGate = currentStep == -1 && !showManageAccount

            if (currentStep in -1..4 && !hideBottomBarForStripeGate) {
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
                            Text(stringResource(R.string.action_previous), style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    if (showManageAccount) {
                        Button(
                            onClick = { viewModel.fetchManageAccountUrl() },
                            enabled = loginLinkUrl != "",
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF007AFF),
                                disabledContainerColor = Color(0xFF9E9E9E),
                                disabledContentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (loginLinkUrl == "") {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                Text(
                                    stringResource(R.string.action_manage_account),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
                            }
                        }
                    } 
                    
                    val showNoResultsInStep1 = currentStep == 1 && searchQuery.isNotEmpty() && 
                        (searchPlaygroundsState is com.moveup.semicolonltd.presentation.home.UiState.Success && 
                         (searchPlaygroundsState as com.moveup.semicolonltd.presentation.home.UiState.Success).data.playgrounds.isEmpty() ||
                         searchPlaygroundsState is com.moveup.semicolonltd.presentation.home.UiState.Error)

                    if (!showManageAccount && !showNoResultsInStep1) {
                        Button(
                            onClick = { 
                            var isValidStep = true
                            
                            when (currentStep) {
                                1 -> { // Step 1: Where
                                    if (formData.location.isBlank()) {
                                        isValidStep = false
                                        val msgStore = context.getString(R.string.msg_select_playground)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(msgStore)
                                        }
                                    }
                                }
                                2 -> { // Step 2: When
                                    if (formData.date.isBlank()) {
                                        isValidStep = false
                                        val msgStoreDate = context.getString(R.string.msg_select_date)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(msgStoreDate)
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
                                                val msgStoreStart = context.getString(R.string.msg_start_time_future)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(msgStoreStart)
                                                }
                                            }

                                            if (isValidStep && !endTime.isAfter(startTime)) {
                                                isValidStep = false
                                                val msgStoreEnd = context.getString(R.string.msg_end_time_after_start)
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(msgStoreEnd)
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
                                        val reqTitle = context.getString(R.string.msg_title_required)
                                        val reqDesc = context.getString(R.string.msg_description_required)
                                        formData = formData.copy(
                                            titleError = if (!isTitleValid) reqTitle else null,
                                            descriptionError = if (!isDescValid) reqDesc else null
                                        )
                                    }
                                }
                                4 -> { // Step 4: Payment (Submission)
                                    if (formData.price.isBlank()) {
                                        isValidStep = false
                                        val msgStorePrice = context.getString(R.string.msg_enter_price)
                                        scope.launch {
                                            snackbarHostState.showSnackbar(msgStorePrice)
                                        }
                                    } else {
                                         // Submit match creation
                                         val playersPerSide = formData.playersPerSide
                                         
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
                        enabled = isNextEnabled && createMatchState !is com.moveup.semicolonltd.presentation.home.UiState.Loading && stripeGateState !is StripeGateState.Loading,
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
                                if (currentStep == 4) stringResource(R.string.action_create_match) else stringResource(R.string.action_next),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
                        }
                        }
                    } // end if (!showManageAccount && !showNoResultsInStep1)
                }
            }
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier.padding(padding).fillMaxSize(),
            state = pullRefreshState
        ) {
            Column(
                modifier = Modifier
                    .background(Color(0xFFF9F9F9))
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
                    0 ->  IntroStep()
                    -1 -> when (val state = stripeGateState) {
                        is StripeGateState.Loading -> StripeConnectGate(
                            isLoading = true,
                            isConnectLoading = false,
                            onConnectClick = {},
                            onNextClick = {},
                            onBackClick = onBackClick
                        )
                        is StripeGateState.NotConnected -> StripeConnectGate(
                            isLoading = false,
                            isConnectLoading = onboardingUrl == "",
                            onConnectClick = { viewModel.fetchOnboardingUrl() },
                            onNextClick = { currentStep = 0 },
                            onBackClick = onBackClick
                        )
                        is StripeGateState.Pending -> StripeStatusScreen(
                            isPending = true,
                            requirements = emptyList(),
                            isActionLoading = loginLinkUrl == "",
                            onActionClick = { viewModel.fetchManageAccountUrl() },
                            onRefreshClick = { viewModel.loadStripeConnectStatus() }
                        )
                        is StripeGateState.Incomplete -> StripeStatusScreen(
                            isPending = false,
                            requirements = state.requirements,
                            isActionLoading = loginLinkUrl == "",
                            onActionClick = { viewModel.fetchManageAccountUrl() },
                            onRefreshClick = { viewModel.loadStripeConnectStatus() }
                        )
                        is StripeGateState.Active -> { currentStep =0 }
                    }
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
                        onAddPlaygroundClick = onAddPlaygroundClick,
                        enabled = !isEdit,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it }
                    )
                    2 -> Step2When(formData) { formData = it }
                    3 -> Step3Settings(
                        data = formData,
                        playgroundDetails = selectedPlaygroundDetails,
                        onUpdate = { formData = it }
                    )
                    4 -> Step4Payment(formData, feeRate = feeRate) { formData = it }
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
}

@Composable
fun Stepper(currentStep: Int, onStepClick: (Int) -> Unit) {
    val steps = listOf(
        stringResource(R.string.step_where),
        stringResource(R.string.step_when),
        stringResource(R.string.step_settings),
        stringResource(R.string.step_payment)
    )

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
    val steps = listOf(
        stringResource(R.string.step_where),
        stringResource(R.string.step_when),
        stringResource(R.string.step_settings),
        stringResource(R.string.step_payment)
    )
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
            text = stringResource(R.string.msg_no_results_add_playground),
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
            stringResource(R.string.title_how_match_creation_works),
            style = MaterialTheme.typography.titleLarge,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.msg_match_creation_desc),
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
    onAddPlaygroundClick: () -> Unit,
    enabled: Boolean = true,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit
) {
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
            onValueChange = onSearchQueryChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.5f),
            placeholder = { 
                Text(
                    text = stringResource(R.string.hint_search),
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
                                text = stringResource(R.string.action_start_adding_playground),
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
                                    .clickable(enabled = enabled) { 
                                        if (isSelected) {
                                             onUpdate("", "", "", null)
                                        } else {
                                              onUpdate(location.id, location.name, location.description, location.distance)
                                             onSearchQueryChange("") // Clear search after selection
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
    val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH)
    
    Column(modifier = Modifier.padding(16.dp)) {
        Text(stringResource(R.string.label_select_date), fontWeight = FontWeight.Normal, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))
        val selectDateText = stringResource(R.string.label_select_date)
        OutlinedTextField(
            value = selectedDate?.format(dateFormatter) ?: data.date.ifEmpty { selectDateText },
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
            Text(stringResource(R.string.label_start_time), fontWeight = FontWeight.Normal, color = Color.Black)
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
                        onUpdate(data.copy(startTime = String.format(Locale.US, "%02d:%02d %s", newHour, startMinute, startPeriod)))
                    },
                    onHourDecrement = {
                        val newHour = if (startHour <= 1) 12 else startHour - 1
                        onUpdate(data.copy(startTime = String.format(Locale.US, "%02d:%02d %s", newHour, startMinute, startPeriod)))
                    },
                    onMinuteIncrement = {
                        val newMinute = (startMinute + 5) % 60
                        onUpdate(data.copy(startTime = String.format(Locale.US, "%02d:%02d %s", startHour, newMinute, startPeriod)))
                    },
                    onMinuteDecrement = {
                        val newMinute = if (startMinute < 5) 55 else startMinute - 5
                        onUpdate(data.copy(startTime = String.format(Locale.US, "%02d:%02d %s", startHour, newMinute, startPeriod)))
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Text(stringResource(R.string.label_end_time), fontWeight = FontWeight.Normal, color = Color.Black)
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
                        onUpdate(data.copy(endTime = String.format(Locale.US, "%02d:%02d %s", newHour, endMinute, endPeriod)))
                    },
                    onHourDecrement = {
                        val newHour = if (endHour <= 1) 12 else endHour - 1
                        onUpdate(data.copy(endTime = String.format(Locale.US, "%02d:%02d %s", newHour, endMinute, endPeriod)))
                    },
                    onMinuteIncrement = {
                        val newMinute = (endMinute + 5) % 60
                        onUpdate(data.copy(endTime = String.format(Locale.US, "%02d:%02d %s", endHour, newMinute, endPeriod)))
                    },
                    onMinuteDecrement = {
                        val newMinute = if (endMinute < 5) 55 else endMinute - 5
                        onUpdate(data.copy(endTime = String.format(Locale.US, "%02d:%02d %s", endHour, newMinute, endPeriod)))
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Calculate Duration
            val formatDurationGame = stringResource(R.string.format_duration_game)
            val msgDurationZero = stringResource(R.string.msg_duration_zero)
            val msgDurationUnknown = stringResource(R.string.msg_duration_unknown)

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
                    if (result.isNotEmpty()) String.format(Locale.US, formatDurationGame, result) else msgDurationZero
                } catch (e: Exception) {
                    msgDurationUnknown
                }
            }

            val startTimeError = remember(data.date, data.startTime) {
                if (data.date.isBlank()) null
                else {
                    try {
                        val dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH)
                        val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
                        val selectedDate = LocalDate.parse(data.date, dateFormatter)
                        val startTime = LocalTime.parse(data.startTime, timeFormatter)
                        val now = java.time.LocalDateTime.now()
                        val selectedDateTime = java.time.LocalDateTime.of(selectedDate, startTime)
                        
                        if (java.time.Duration.between(now, selectedDateTime).toHours() < 24) {
                            true
                        } else null
                    } catch (e: Exception) {
                        null
                    }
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
                    tint = if (startTimeError == true) Color(0xFFB00020) else Color(0xFF007AFF),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (startTimeError == true) stringResource(R.string.msg_start_time_future) else durationText,
                    color = if (startTimeError == true) Color(0xFFB00020) else Color.Gray,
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
    val reqTitle = stringResource(R.string.msg_title_required)
    val reqDesc = stringResource(R.string.msg_description_required)

    Column(modifier = Modifier
        .padding(16.dp)
        .verticalScroll(rememberScrollState())) {
        
        InputGroup(
            label = stringResource(R.string.label_title), 
            value = data.title,
            hint = stringResource(R.string.hint_enter_match_title),
            isError = data.titleError != null,
            errorMessage = data.titleError,
            onValueChange = { 
                val isValid = requiredValidator(it)
                onUpdate(data.copy(
                    title = it, 
                    titleError = if (isValid) null else reqTitle
                )) 
            }
        )
        InputGroup(
            label = stringResource(R.string.label_description), 
            value = data.description,
            hint = stringResource(R.string.hint_fill_match_details),
            lines = 3,
            isError = data.descriptionError != null,
            errorMessage = data.descriptionError,
            onValueChange = { 
                val isValid = requiredValidator(it)
                onUpdate(data.copy(
                    description = it,
                    descriptionError = if (isValid) null else reqDesc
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
                    onSlotSelected = { slot, value ->
                        onUpdate(data.copy(gameType = slot, playersPerSide = value))
                        showSlotsSheet = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        Text(color = Color.Black,text=stringResource(R.string.label_gender_options), fontWeight = FontWeight.Normal)
        
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RadioButtonOption(selected = data.gender == "co_ed", label = stringResource(R.string.gender_co_ed), onClick = { onUpdate(data.copy(gender = "co_ed")) })
            Spacer(modifier = Modifier.weight(1f))
            RadioButtonOption(selected = data.gender == "male", label = stringResource(R.string.gender_men), onClick = { onUpdate(data.copy(gender = "male")) })
        }
        RadioButtonOption(selected = data.gender == "female", label = stringResource(R.string.gender_women), onClick = { onUpdate(data.copy(gender = "female")) })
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
fun Step4Payment(data: MatchFormData, feeRate: Double, onUpdate: (MatchFormData) -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Price Per Player
            Column(modifier = Modifier.weight(0.45f)) {
                Text(
                    text = stringResource(R.string.label_price_per_player),
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = data.price,
                    onValueChange = { newPrice ->
                        val priceNum = newPrice.toDoubleOrNull() ?: 0.0
                        // If Price = Received * (1 + feeRate), then Received = Price / (1 + feeRate)
                        val multiplier = 1.0 + feeRate
                        val received = if (priceNum > 0) String.format(java.util.Locale.US, "%.2f", priceNum / multiplier) else ""
                        onUpdate(data.copy(price = newPrice, receivedPrice = received))
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    )
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Fees label
                val p = data.price.toDoubleOrNull() ?: 0.0
                val r = data.receivedPrice.toDoubleOrNull() ?: 0.0
                val fee = if (p > 0 && r > 0 && p > r) (p - r) else 0.0
                Text(
                    text = stringResource(R.string.format_fees, String.format(java.util.Locale.US, "%.2f", fee), data.currency),
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
            
            // Swap Icon
            Text(
                text = "⇄",
                color = Color.Black,
                fontSize = 20.sp,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .padding(top = 16.dp) // align roughly with text fields
            )
            
            // Received Per Player
            Column(modifier = Modifier.weight(0.45f)) {
                Text(
                    text = stringResource(R.string.label_received_per_player),
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = data.receivedPrice,
                    onValueChange = { newReceived ->
                        val recNum = newReceived.toDoubleOrNull() ?: 0.0
                        // Price = Received * (1 + feeRate)
                        val multiplier = 1.0 + feeRate
                        val price = if (recNum > 0) String.format(java.util.Locale.US, "%.2f", recNum * multiplier) else ""
                        onUpdate(data.copy(receivedPrice = newReceived, price = price))
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    )
                )
                
                // Invisible spacer to match the left column's height
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = " ", fontSize = 12.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Notes Section
        Text(
            text = stringResource(R.string.label_notes),
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        val notes = listOf(
            stringResource(R.string.msg_uncompleted_phone),
            stringResource(R.string.msg_uncompleted_phone),
            stringResource(R.string.msg_uncompleted_phone)
        )
        notes.forEach { note ->
            Row(modifier = Modifier.padding(bottom = 12.dp)) {
                Text(
                    text = "•",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = note,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }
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
        Text(stringResource(R.string.title_success), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            stringResource(R.string.msg_match_created),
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
            Text(color = Color.White, text = stringResource(R.string.action_view_match), fontWeight = FontWeight.Normal)
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onAddAnother,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(stringResource(R.string.action_add_another_match), color = BrandBlue, fontWeight = FontWeight.Normal)
        }
    }
}

@Composable
fun SlotsBottomSheet(
    slots: List<String>,
    selectedSlot: String,
    onSlotSelected: (String, Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = stringResource(R.string.title_select_game_type),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        if (slots.isEmpty()) {
            Text(
                text = stringResource(R.string.msg_no_game_types),
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 16.dp)
            )
            val defaults = listOf("5 a side", "7 a side", "11 a side")
            defaults.forEach { slot ->
                SlotItem(
                    label = slot,
                    isSelected = selectedSlot == slot,
                    onClick = { 
                        val value = slot.split(" ").firstOrNull()?.toIntOrNull() ?: 5
                        onSlotSelected(slot, value) 
                    }
                )
            }
        } else {
            androidx.compose.foundation.lazy.LazyColumn {
                items(slots.size) { index ->
                    val slot = slots[index]
                    val label = if (slot.contains("side", ignoreCase = true)) slot else stringResource(R.string.format_a_side, slot)
                    SlotItem(
                        label = label,
                        isSelected = selectedSlot == label,
                        onClick = { 
                            val value = slot.toIntOrNull() ?: 5
                            onSlotSelected(label, value) 
                        }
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
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
    ) {
        if (isLoading) {
            // Simple centered loading indicator while status is being fetched
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color(0xFF007AFF),
                strokeWidth = 3.dp
            )
        } else {
            // ── Main content ────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(1f))

                // Lottie animation (wallet / payment)
                val composition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(R.raw.payment)
                )
                val progress by animateLottieCompositionAsState(
                    composition = composition,
                    iterations = LottieConstants.IterateForever
                )
                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.size(220.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Title
                Text(
                    text = stringResource(R.string.title_connect_stripe),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1C1E),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Subtitle
                Text(
                    text = stringResource(R.string.msg_connect_stripe_desc),
                    fontSize = 14.sp,
                    color = Color(0xFF8E8E93),
                    lineHeight = 22.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.weight(1f))
            }

            // ── Bottom button pinned ─────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onConnectClick,
                    enabled = !isConnectLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF007AFF),
                        disabledContainerColor = Color(0xFFA0AEC0)
                    )
                ) {
                    if (isConnectLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.action_connect_stripe),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = "→",
                                fontSize = 18.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.msg_stripe_required),
                    fontSize = 11.sp,
                    color = Color(0xFF8E8E93),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }
    }
}


// ─────────────────────────────────────────────
// Shown when stripe status is pending or incomplete
// ─────────────────────────────────────────────
@Composable
fun StripeStatusScreen(
    isPending: Boolean,                  // true = pending, false = incomplete
    requirements: List<String>,          // populated when incomplete
    isActionLoading: Boolean = false,
    onActionClick: () -> Unit,           // Refresh (pending) or Manage Account (incomplete)
    onRefreshClick: () -> Unit
) {
    val statusRed    = Color(0xFFFF3B30)
    val statusYellow = Color(0xFFFFC107)
    val primaryBlue  = Color(0xFF007AFF)
    val textGray     = Color(0xFF8E8E93)
    val textBlack    = Color(0xFF1C1C1E)
    val cardBg       = Color(0xFFF2F2F7)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9F9F9))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Lottie animation
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val composition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(R.raw.payment)
                )
                val progress by animateLottieCompositionAsState(
                    composition,
                    iterations = LottieConstants.IterateForever
                )
                LottieAnimation(
                    composition = composition,
                    progress = { progress },
                    modifier = Modifier.size(250.dp)
                )
            }

            // 2. Title with colored status word
            val stripeAccountLabel = stringResource(R.string.title_stripe_account_status)
            val pendingLabel = stringResource(R.string.status_pending)
            val incompleteLabel = stringResource(R.string.status_incomplete)

            val titleAnnotated = buildAnnotatedString {
                append(stripeAccountLabel)
                withStyle(
                    style = SpanStyle(
                        color = if (isPending) statusRed else statusYellow
                    )
                ) {
                    append(if (isPending) pendingLabel else incompleteLabel)
                }
            }
            Text(
                text = titleAnnotated,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = textBlack
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Subtitle
            Text(
                text = stringResource(R.string.msg_complete_stripe_data),
                fontSize = 14.sp,
                color = textGray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Notes card — only for incomplete
            if (!isPending && requirements.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cardBg, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.title_notes),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = textBlack
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        requirements.forEach { field ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 3.dp)
                            ) {
                                Text(
                                    text = "•",
                                    fontSize = 16.sp,
                                    color = textGray,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                // Format snake_case field names to readable text
                                Text(
                                    text = field.replace("_", " ").replace(".", " ").split(" ")
                                        .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } },
                                    fontSize = 13.sp,
                                    color = textBlack
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.weight(0.5f))
        }
    }
}


@Composable
fun PreviewAddNewMatch() {

    AddNewMatchScreen()
}
