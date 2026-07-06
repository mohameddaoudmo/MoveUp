package com.moveup.semicolonltd.presentation.add_playground

import android.net.Uri
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.moveup.semicolonltd.presentation.common.KmpLottieAnimation
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import com.moveup.semicolonltd.domain.repository.Result
import com.moveup.semicolonltd.presentation.auth.components.CountryPickerBottomSheet
import com.moveup.semicolonltd.core.util.CountryHelper
import com.moveup.semicolonltd.core.util.Country
import coil3.compose.rememberAsyncImagePainter
import coil3.svg.SvgDecoder
import coil3.request.ImageRequest
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState


// --- Colors & Data (Matching AddNewMatchScreen) ---
val BrandBlue = Color(0xFF007AFF)
val LightGrayBg = Color(0xFFF5F5F5)
val TextGray = Color(0xFF6B7280)
val BorderGray = Color(0xFFE5E7EB)
val VisaBlue = Color(0xFF0085C4)
val LineGray = Color(0xFFE0E0E0)
val StepGray = Color(0xFFE0E0E0)

data class PlaygroundFormData(
    // Basic Info
    val name: String = "",
    val owner: String = "",
    val address: String = "",
    val city: String = "",
    val phone: String = "",
    val countryCode: String = "+20",
    val email: String = "",
    // Facilities
    val selectedPlayers: Set<String> = setOf("5 a side"),
    val grassType: String = "",
    val accessType: String = "Public",
    // Accessibility
    val accessibilityFeatures: Map<String, Boolean> = emptyMap(),
    // Media & Location
    val locationName: String = "",
    val locationAddress: String = "",
    val locationLatitude: Double? = null,
    val locationLongitude: Double? = null,
    val imageUris: List<Uri> = emptyList(),
    val notes: String = "",

    // Validation Errors
    val nameError: String? = null,
    val ownerError: String? = null,
    val addressError: String? = null,
    val cityError: String? = null,
    val phoneError: String? = null,
    val emailError: String? = null,
    val grassError: String? = null,
    val playersError: String? = null,
    val locationError: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlaygroundScreen(
    onNavigateBack: () -> Unit,
    onNavigateHome: () -> Unit,
    viewModel: AddPlaygroundViewModel = koinViewModel(),
    navController: androidx.navigation.NavController? = null,
    onNavigateToMap: () -> Unit = {},
    playgroundId: String? = null
) {
    LaunchedEffect(playgroundId) {
        viewModel.setPlaygroundId(playgroundId)
    }

    val isEditMode = playgroundId != null
    val context = LocalContext.current

    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    // var currentStep by remember { mutableIntStateOf(0) } // 0: Intro, 1-4: Form, 5: Success
    val formData by viewModel.formData.collectAsState()
    val mediaItems by viewModel.mediaItems.collectAsState()
    val submissionState by viewModel.submissionState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Observe Location Result
    val savedStateHandle = navController?.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(savedStateHandle) {
        savedStateHandle?.getLiveData<String>("location_result")?.observeForever { result ->
            if (result.isNotEmpty()) {
                viewModel.updateLocation(result)
                savedStateHandle.remove<String>("location_result")
            }
        }
    }

    LaunchedEffect(submissionState) {
        when (val state = submissionState) {
            is Result.Success -> {
                viewModel.resetSubmissionState()
                currentStep = 5
            }
            is Result.Error -> {
                val errorTitle = org.jetbrains.compose.resources.getString(Res.string.title_error)
                scope.launch {
                    snackbarHostState.showSnackbar("$errorTitle: ${state.exception.message}")
                }
                viewModel.resetSubmissionState()
            }
            else -> {}
        }
    }

    Scaffold(
        modifier = Modifier.background(Color.White),
        contentColor = Color.White,
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (currentStep in 1..4) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White
                    ),
                    title = {
                        Text(
                            stringResource(if (isEditMode) Res.string.title_edit_playground else Res.string.title_add_new_playground),
                            color = Color.Black,
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (currentStep > 1) {
                                currentStep--
                            } else {
                                onNavigateBack()
                            }
                        }) {
                             Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_back))
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (currentStep in 0..4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(8.dp),
                            enabled = submissionState !is Result.Loading,
                             colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandBlue)
                        ) {
                            Text(stringResource(Res.string.action_previous), style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Button(
                        onClick = {
                            var isValidStep = true
                            when (currentStep) {
                                1 -> { // Basic Info Validation
                                    isValidStep = viewModel.validateStep1()
                                     if (!isValidStep) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(org.jetbrains.compose.resources.getString(Res.string.msg_check_errors))
                                        }
                                    }
                                }
                                2 -> { // Facilities Validation
                                    isValidStep = viewModel.validateStep2()
                                     if (!isValidStep) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(org.jetbrains.compose.resources.getString(Res.string.msg_select_player_grass))
                                        }
                                    }
                                }
                                3 -> {}
                                4 -> {
                                    isValidStep = viewModel.validateStep4()
                                     if (!isValidStep) {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(org.jetbrains.compose.resources.getString(Res.string.msg_select_location_prompt))
                                        }
                                    }
                                }
                            }

                            if (isValidStep) {
                                if (currentStep < 4) {
                                    currentStep++
                                } else {
                                    viewModel.submitPlayground(formData)
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        enabled = submissionState !is Result.Loading,
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (submissionState is Result.Loading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                         } else {
                            Text(
                                if (currentStep == 4) {
                                    if (isEditMode) stringResource(Res.string.action_update) else stringResource(Res.string.action_create)
                                } else if (currentStep == 0) {
                                    stringResource(Res.string.action_start_now)
                                } else {
                                    stringResource(Res.string.action_next)
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Show Stepper only on form steps
            if (currentStep in 1..4) {
                Stepper(currentStep) { step ->
                    // Only allow going back
                    if (step < currentStep) {
                        currentStep = step
                    }
                }
            }

            Spacer(modifier = Modifier.height(15.dp))
            
            // Content Switcher
            Box(modifier = Modifier.weight(1f)) {
                when (currentStep) {
                    0 -> IntroStep(isEditMode = isEditMode, onStart = { currentStep = 1 })
                    1 -> Step1BasicInfo(
                        data = formData,
                        onUpdate = { viewModel.updateFormData(it) }
                    )
                    2 -> Step2Facilities(
                        data = formData,
                        onUpdate = { viewModel.updateFormData(it) }
                    )
                    3 -> Step3Accessibility(
                        data = formData,
                        onUpdate = { viewModel.updateFormData(it) }
                    )
                    4 -> Step4Media(
                        locationName = formData.locationName,
                        locationError = formData.locationError,
                        mediaItems = mediaItems,
                        onAddImage = { viewModel.addImage(it) },
                        onRemoveImage = { viewModel.removeImage(it) },
                        onNavigateToMap = if (isEditMode) null else onNavigateToMap,
                        notes = formData.notes,
                        onNotesChange = { viewModel.updateFormData(formData.copy(notes = it)) }
                    )

                    5 -> SuccessStep(
                        isEditMode = isEditMode,
                        onHome = onNavigateBack,
                        onAddAnother = {
                            currentStep = 0
                            viewModel.updateFormData(PlaygroundFormData())
                        }
                    )

                }
            }
        }
    }
}

// --- Stepper Component (Duplicated from AddNewMatchScreen) ---
@Composable
fun Stepper(currentStep: Int, onStepClick: (Int) -> Unit) {
    val steps = listOf(
        stringResource(Res.string.label_basic_info_step),
        stringResource(Res.string.label_facilities_step),
        stringResource(Res.string.label_access_step),
        stringResource(Res.string.label_media_step)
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
                    .clickable(enabled = stepNumber < currentStep) { onStepClick(stepNumber) }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Left Line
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

                    // Right Line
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

// --- Steps ---

@Composable
fun IntroStep(isEditMode: Boolean, onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        com.moveup.semicolonltd.presentation.common.KmpLottieAnimation(
            rawResName = "add_new_playground",
            modifier = Modifier.size(300.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))
        Text(
            stringResource(if (isEditMode) Res.string.title_edit_playground else Res.string.title_add_new_playground),
            style = MaterialTheme.typography.titleLarge,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            stringResource(if (isEditMode) Res.string.msg_edit_playground_intro else Res.string.msg_add_playground_intro),
            textAlign = TextAlign.Center,
            color = Color.Gray,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun Step1BasicInfo(
    data: PlaygroundFormData,
    onUpdate: (PlaygroundFormData) -> Unit
) {
    var showCountryPickerSheet by remember { mutableStateOf(false) }
    // Default country if code is empty or find by code
    val selectedCountry = remember(data.countryCode) {
        CountryHelper.getCountries().find { it.dialCode == data.countryCode } 
            ?: Country("Egypt", "EG", "🇪🇬", "+20")
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text(stringResource(Res.string.title_basic_info), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Text(stringResource(Res.string.label_essential_details), fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        LabeledTextField(
            label = stringResource(Res.string.label_playground_name),
            value = data.name,
            placeholder = stringResource(Res.string.hint_playground_name),
            onValueChange = { onUpdate(data.copy(name = it)) },
            error = data.nameError
        )
        LabeledTextField(
            label = stringResource(Res.string.label_owner_org),
            value = data.owner,
            placeholder = stringResource(Res.string.hint_enter_owner),
            onValueChange = { onUpdate(data.copy(owner = it)) },
            error = data.ownerError
        )
        LabeledTextField(
            label = stringResource(Res.string.label_address),
            value = data.address,
            placeholder = stringResource(Res.string.hint_enter_address),
            onValueChange = { onUpdate(data.copy(address = it)) },
            error = data.addressError
        )
        LabeledTextField(
            label = stringResource(Res.string.label_city),
            value = data.city,
            placeholder = stringResource(Res.string.hint_enter_city),
            onValueChange = { onUpdate(data.copy(city = it)) },
            error = data.cityError
        )
        
        // Phone with Country Picker
        Text(stringResource(Res.string.label_playground_number), fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 8.dp), color = Color.Black)
        
        OutlinedTextField(
            value = data.phone,
            onValueChange = { onUpdate(data.copy(phone = it)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(stringResource(Res.string.hint_phone_number), color = Color.Gray) },
            isError = data.phoneError != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF007AFF),
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            leadingIcon = {
                Row(
                    modifier = Modifier
                        .height(56.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                        .background(Color(0xFFF0F0F0))
                        .clickable { showCountryPickerSheet = true }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedCountry.dialCode,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Select Country",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )
        if (data.phoneError != null) {
            Text(
                text = data.phoneError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }

        if (showCountryPickerSheet) {
            CountryPickerBottomSheet(
                onDismiss = { showCountryPickerSheet = false },
                showDialCode = true,
                onCountrySelected = { country ->
                    onUpdate(data.copy(countryCode = country.dialCode))
                    showCountryPickerSheet = false
                }
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        LabeledTextField(
            label = stringResource(Res.string.label_email_address),
            value = data.email,
            placeholder = stringResource(Res.string.hint_email),
            onValueChange = { onUpdate(data.copy(email = it)) },
            keyboardType = KeyboardType.Email,
            error = data.emailError
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step2Facilities(
    data: PlaygroundFormData,
    onUpdate: (PlaygroundFormData) -> Unit
) {
    var showGrassSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val grassTypes = listOf("Artificial Grass Pitch", "Grass Pitches", "Sports Hall")

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text(stringResource(Res.string.title_facilities_surface), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Text(stringResource(Res.string.label_field_details), fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(Res.string.label_players_per_side), fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 12.dp), color = Color.Black)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("5 a side", "7 a side", "9 a side", "11 a side", "13 a side").forEach { type ->
                val isSelected = data.selectedPlayers.contains(type)
                Surface(
                    onClick = { 
                        val newSelection = if (isSelected) {
                            data.selectedPlayers - type
                        } else {
                            data.selectedPlayers + type
                        }
                        onUpdate(data.copy(selectedPlayers = newSelection)) 
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, if (isSelected) BrandBlue else BorderGray),
                    color = if (isSelected) BrandBlue else Color.White,
                    modifier = Modifier.height(40.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = type,
                            color = if (isSelected) Color.White else BrandBlue,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(Res.string.label_grass_type), fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 8.dp), color = Color.Black)
        OutlinedTextField(
            value = data.grassType,
            onValueChange = {},
            readOnly = true,
            placeholder = { Text(stringResource(Res.string.hint_select_grass_type), color = Color.Gray) },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null, tint = Color.Gray) },
            enabled = false,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showGrassSheet = true },
             colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.Black,
                disabledBorderColor = BorderGray,
                disabledPlaceholderColor = Color.Gray,
                disabledTrailingIconColor = Color.Gray,
                disabledContainerColor = Color.White
            ),

            shape = RoundedCornerShape(8.dp)
        )

        if (showGrassSheet) {
            ModalBottomSheet(
                onDismissRequest = { showGrassSheet = false },
                sheetState = sheetState,
                containerColor = Color.White
            ) {
                GrassTypeBottomSheet(
                    types = grassTypes,
                    selectedType = data.grassType,
                    onTypeSelected = { type ->
                        onUpdate(data.copy(grassType = type))
                        showGrassSheet = false
                    }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Access Type hidden as requested
    }
}

@Composable
fun Step3Accessibility(
    data: PlaygroundFormData,
    onUpdate: (PlaygroundFormData) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text(stringResource(Res.string.title_accessibility), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Text(stringResource(Res.string.label_features_available), fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        FeatureGroup(
            title = stringResource(Res.string.title_parking_entrance),
            features = listOf(
                stringResource(Res.string.accessibility_parking),
                stringResource(Res.string.accessibility_doorways), // Replaced "Finding & Reaching Entrance" with doorways if appropriate, or I should add a new string.
                stringResource(Res.string.accessibility_reception),
                stringResource(Res.string.accessibility_doorways),
                stringResource(Res.string.accessibility_emergency)
            ),
            selectedFeatures = data.accessibilityFeatures,
            onToggle = { key, value ->
                val newFeatures = data.accessibilityFeatures.toMutableMap()
                newFeatures[key] = value
                onUpdate(data.copy(accessibilityFeatures = newFeatures))
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        FeatureGroup(
            title = stringResource(Res.string.title_social_activity),
            features = listOf(
                stringResource(Res.string.accessibility_activity),
                stringResource(Res.string.accessibility_spectator)
            ),
            selectedFeatures = data.accessibilityFeatures,
            onToggle = { key, value ->
                val newFeatures = data.accessibilityFeatures.toMutableMap()
                newFeatures[key] = value
                onUpdate(data.copy(accessibilityFeatures = newFeatures))
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        FeatureGroup(
            title = stringResource(Res.string.title_facilities_group),
            features = listOf(
                stringResource(Res.string.accessibility_changing),
                stringResource(Res.string.accessibility_toilets)
            ),
            selectedFeatures = data.accessibilityFeatures,
            onToggle = { key, value ->
                val newFeatures = data.accessibilityFeatures.toMutableMap()
                newFeatures[key] = value
                onUpdate(data.copy(accessibilityFeatures = newFeatures))
            }
        )
    }
}

@Composable
fun FeatureGroup(
    title: String,
    features: List<String>,
    selectedFeatures: Map<String, Boolean>,
    onToggle: (String, Boolean) -> Unit
) {
    Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)
    Spacer(modifier = Modifier.height(8.dp))
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            features.forEach { feature ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(feature, fontSize = 14.sp, color = Color.Black)
                    Switch(
                        checked = selectedFeatures[feature] ?: false,
                        onCheckedChange = { onToggle(feature, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = BrandBlue,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = LineGray
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun Step4Media(
    locationName: String,
    locationError: String?, // Added param
    mediaItems: List<MediaItem>,
    onAddImage: (Uri) -> Unit,
    onRemoveImage: (MediaItem) -> Unit,
    onNavigateToMap: (() -> Unit)?,
    notes: String,
    onNotesChange: (String) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { onAddImage(it) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        Text(stringResource(Res.string.title_media_location), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Text(stringResource(Res.string.label_photos_location), fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))

        LabeledReadOnlyField(
            label = stringResource(Res.string.label_location),
            value = locationName.ifEmpty { stringResource(Res.string.hint_select_location_map) },
            trailingContent = { Icon(Icons.Default.LocationOn, null, tint = BrandBlue) },
            error = locationError,
            onClick = onNavigateToMap ?: {}
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(stringResource(Res.string.label_media), fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 8.dp), color = Color.Black)
        
        // Media Grid
        MediaGrid(
            mediaItems = mediaItems,
            onAddClick = { launcher.launch("image/*") },
            onRemoveClick = onRemoveImage
        )

        Spacer(modifier = Modifier.height(24.dp))

        LabeledTextField(
            label = stringResource(Res.string.label_internal_notes),
            value = notes,
            placeholder = stringResource(Res.string.hint_write_notes),
            onValueChange = onNotesChange,
            singleLine = false,
            minLines = 3
        )
    }
}

@Composable
fun SuccessStep(
    isEditMode: Boolean = false,
    onHome: () -> Unit,
    onAddAnother: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF4CAF50),
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            stringResource(Res.string.title_great_job),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4CAF50)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            stringResource(if (isEditMode) Res.string.msg_playground_updated_success else Res.string.msg_playground_added_success),
            textAlign = TextAlign.Center,
            color = Color.Gray,
            fontSize = 16.sp
        )
        Spacer(modifier = Modifier.height(64.dp))

        Button(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(stringResource(Res.string.action_go_home), fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        if (!isEditMode) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onAddAnother,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandBlue),
                border = BorderStroke(1.dp, BrandBlue)
            ) {
                Text(stringResource(Res.string.action_add_another), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun LabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    readOnly: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    error: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(label, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 8.dp), color = Color.Black)
        
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            placeholder = { Text(placeholder, color = Color.Gray) },
            trailingIcon = trailingIcon,
            leadingIcon = leadingIcon,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = singleLine,
            minLines = minLines,
            isError = error != null,
            enabled = onClick == null, // Disable direct typing if it's a click-only field
            interactionSource = interactionSource,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White, 
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                focusedBorderColor = Color(0xFF007AFF), 
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                disabledBorderColor = Color.LightGray.copy(alpha = 0.5f),
                errorBorderColor = MaterialTheme.colorScheme.error,
                cursorColor = Color(0xFF007AFF),
                disabledTextColor = Color.Black
            )
        )
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
    }
}

@Composable
fun LabeledReadOnlyField(
    label: String, 
    value: String, 
    trailingContent: (@Composable () -> Unit)? = null,
    error: String? = null, 
    leadingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
     Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(label, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 8.dp), color = Color.Black)
        OutlinedTextField(
            value = value, onValueChange = {},
            readOnly = true,
            trailingIcon = trailingContent,
            leadingIcon= leadingContent,
            modifier = Modifier.fillMaxWidth().clickable { onClick() },
            enabled = false, // Disable typing, handle click on modifier
            shape = RoundedCornerShape(12.dp),
            isError = error != null,
            colors = OutlinedTextFieldDefaults.colors(
                disabledContainerColor = Color.White, 
                disabledBorderColor = Color.LightGray.copy(alpha = 0.5f),
                disabledTextColor = Color.Black,
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
    }
}

@Composable
fun GrassTypeBottomSheet(
    types: List<String>,
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = stringResource(Res.string.hint_select_grass_type),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        androidx.compose.foundation.lazy.LazyColumn {
            items(types.size) { index ->
                val type = types[index]
                SheetItem(
                    label = type,
                    isSelected = selectedType == type,
                    onClick = { onTypeSelected(type) }
                )
            }
        }
    }
}

@Composable
fun SheetItem(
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
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 16.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) BrandBlue else Color.Black
            )
        }
        
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = BrandBlue,
                modifier = Modifier.size(24.dp)
            )
        }
    }
    HorizontalDivider(color = LineGray.copy(alpha = 0.5f))
}

@Composable
fun MediaGrid(
    mediaItems: List<MediaItem>,
    onAddClick: () -> Unit,
    onRemoveClick: (MediaItem) -> Unit
) {
    val displayItems = mediaItems + null
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.height(250.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        userScrollEnabled = false
    ) {
        items(displayItems.size) { index ->
            val item = displayItems[index]
            if (item == null) {
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LightGrayBg)
                        .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
                        .clickable { onAddClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, null, tint = BrandBlue)
                }
            } else {
                MediaItemView(item = item, onRemove = { onRemoveClick(item) })
            }
        }
    }
}

@Composable
fun MediaItemView(item: MediaItem, onRemove: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
    ) {
        AsyncImage(
            model = item.uri ?: item.remoteUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        
        if (item.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            }
        }
        
        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                .size(20.dp)
        ) {
            Icon(Icons.Default.Close, null, tint = Color.White, modifier = Modifier.size(12.dp))
        }
    }
}


