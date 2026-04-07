package com.moveup.semicolonltd.presentation.auth


import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.core.util.Resource
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.maxkeppeker.sheets.core.models.base.rememberUseCaseState
import com.maxkeppeler.sheets.calendar.CalendarDialog
import com.maxkeppeler.sheets.calendar.models.CalendarConfig
import com.maxkeppeler.sheets.calendar.models.CalendarSelection
import com.moveup.semicolonltd.core.util.CountryHelper
import com.moveup.semicolonltd.core.util.Country
import com.moveup.semicolonltd.presentation.auth.components.CountryPickerBottomSheet

import java.time.format.DateTimeFormatter

// --- MAIN ROUTER ---
@Composable
fun SignUpScreen(
    onBackClick: () -> Unit,
    onNavigateToNext: (String) -> Unit,
    onNavigateToMap: () -> Unit,
    navController: androidx.navigation.NavController? = null,
    viewModel: SignUpViewModel = hiltViewModel()
) {
    val selectedRole by viewModel.selectedRole.collectAsState()
    
    if (selectedRole == "MANAGER") {
        PlaygroundMasterWizard(
            onBackClick = onBackClick,
            onNavigateToNext = onNavigateToNext,
            onNavigateToMap = onNavigateToMap,
            navController = navController,
            viewModel = viewModel
        )
    } else {
        PlayerWizard(
            onBackClick = onBackClick,
            onNavigateToNext = onNavigateToNext,
            onNavigateToMap = onNavigateToMap,
            navController = navController,
            viewModel = viewModel
        )
    }
}

// --- PLAYER MAIN SCREEN (THE WIZARD) ---
@Composable
fun PlayerWizard(
    onBackClick: () -> Unit,
    onNavigateToNext: (String) -> Unit,
    onNavigateToMap: () -> Unit,
    navController: androidx.navigation.NavController? = null,
    viewModel: SignUpViewModel
) {
    // Collect ViewModel State
    val firstName by viewModel.firstName.collectAsState()
    val lastName by viewModel.lastName.collectAsState()
    val nickName by viewModel.nickName.collectAsState()
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val skillLevel by viewModel.skillLevel.collectAsState()
    val email by viewModel.email.collectAsState()
    val dob by viewModel.dateOfBirth.collectAsState()
    val position by viewModel.position.collectAsState()
    val location by viewModel.location.collectAsState()
    val gender by viewModel.gender.collectAsState()
    val password by viewModel.password.collectAsState()
    val nationality by viewModel.nationality.collectAsState()
    val countryCode by viewModel.countryCode.collectAsState()
    val imageUri by viewModel.imageUri.collectAsState()
    
    val locations by viewModel.locations.collectAsState()
    
    // Validation Errors
    val firstNameError by viewModel.firstNameError.collectAsState()
    val lastNameError by viewModel.lastNameError.collectAsState()
    val nickNameError by viewModel.nickNameError.collectAsState()
    val phoneError by viewModel.phoneError.collectAsState()
    val genderError by viewModel.genderError.collectAsState()
    
    val emailError by viewModel.emailError.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()
    val dobError by viewModel.dobError.collectAsState()
    val positionError by viewModel.positionError.collectAsState()
    val locationError by viewModel.locationError.collectAsState()
    
    val skillLevelError by viewModel.skillLevelError.collectAsState()
    val imageError by viewModel.imageError.collectAsState()

    // Sport Selection State
    
    // Sport Selection State
    val categories by viewModel.categories.collectAsState()
    val selectedSport by viewModel.selectedSport.collectAsState()
    
    val signUpState by viewModel.signUpState.collectAsState()
    val validationState by viewModel.validationState.collectAsState()
    val nationalityError by viewModel.nationalityError.collectAsState()

    var currentStep by rememberSaveable { mutableIntStateOf(1) }
    val totalSteps = 4
    
    // Dialog State
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorFieldName by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var errorStep by remember { mutableIntStateOf(1) }
val context = LocalContext.current
    // Handle API Response
    LaunchedEffect(signUpState) {
        when(val state = signUpState) {
            is Resource.Success -> {
                val successfulMsg = state.data?.message ?: context.getString(R.string.msg_sign_up_successful)
                Toast.makeText(context, successfulMsg, Toast.LENGTH_SHORT).show()
                viewModel.resetSignUpState()
                onNavigateToNext(email) 
            }
            is Resource.Error -> {
                // Parse errors and show dialog
                val errors = state.data?.error
                val msgUnexpectedError = context.getString(R.string.msg_unexpected_error)
                val topLevelMessage = state.data?.message ?: state.message ?: msgUnexpectedError
                
                if (!errors.isNullOrEmpty()) {
                    // Get first error for the main Dialog and Step Navigation
                    val firstError = errors.entries.first()
                    val fieldName = firstError.key
                    val rawValue = firstError.value
                    val msgUnknownError = context.getString(R.string.msg_error_generic_unknown)
                    val errorMsg = when (rawValue) {
                        is List<*> -> rawValue.firstOrNull()?.toString() ?: msgUnknownError
                        else -> rawValue.toString()
                    }
                    
                    // Determine which step the field is in
                    val step = when (fieldName.lowercase().trim()) {
                        "firstname", "first_name", "lastname", "last_name", "phone", "phone_number", "phone_no", "nickname", "nick_name", "gender" -> 1
                        "email", "e-mail", "password", "pass", "date_of_birth", "dob", "birth_date", "position_id", "position", "preferred_position", "address", "location" -> 2
                        "self_ranking", "selfranking", "skill_level", "image", "profile_image" -> 3
                        else -> currentStep // Stay on current step if unknown
                    }
                    
                    errorFieldName = fieldName
                    errorMessage = errorMsg
                    errorStep = step
                    showErrorDialog = true
                } else {
                    // Fallback to top-level message if no field-specific errors are found
                    errorFieldName = "General"
                    errorMessage = topLevelMessage
                    errorStep = currentStep
                    showErrorDialog = true
                }
                viewModel.resetSignUpState()
            }
            else -> {}
        }
    }

    // Handle Validation Response
    LaunchedEffect(validationState) {
        when(val state = validationState) {
            is Resource.Success -> {
                if (currentStep < totalSteps) {
                    currentStep++
                }
                viewModel.resetValidationState()
            }
            is Resource.Error -> {
                // Errors are handled by ViewModel setting StateFlows which UI observes inline.
                // We just reset state so it doesn't re-trigger if we navigate back and forth.
                viewModel.resetValidationState()
            }
            else -> {}
        }
    }


    // Observe Location Result from Map Screen
    val savedStateHandle = navController?.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(savedStateHandle) {
        savedStateHandle?.getLiveData<String>("location_result")?.observeForever { result ->
            if (result.isNotEmpty()) {
                viewModel.updateLocation(result)
                savedStateHandle.remove<String>("location_result")
            }
        }
    }

    
    // Local Password State (not in VM for security/simplicity in this scope, or move to VM if needed. 
    // Usually password is kept in VM if needed for API. 
    // Wait, API likely needs password? 
    // The previously shown JSON request `{"FirstName":"hazem56",...}` DOES NOT SHOW PASSWORD.
    // The user request JSON did NOT include password in the success/error examples nor the body snippet.
    // However, usually sign up needs password.
    // The user: "wanna make endpoint of sign up auth/signupplayer ... this endpoint also for sign in" - confusing.
    // But typically you send password.
    // I will assume password might be needed but I didn't add it to ViewModel yet.
    // Let's check `SignUpViewModel` - no password state.
    // Let's Check `SignUpScreen` - `var password by remember { mutableStateOf("") }` (Line 82).
    // I should probably add password to ViewModel to send it.
    // But for now I'll just keep it local and if the API doesn't ask for it (based on user snippet), I won't send it?
    // User snippet: `FirstName`, `LastName`, `phone`, `email`, `self_Ranking`, `position_id`, `address`. NO PASSWORD.
    // It's possible password is sent via email link/OTP or separate flow? Or maybe the user forgot to list it.
    // Given the request "this endpoint also for sign in but for playGroundMAster", it implies a standard flow.
    // I'll stick to what the user provided: The JSON body keys. 
    // If password is required, it will fail and I'll see validation error.
    // I will proceed without sending password for now, relying strictly on the keys provided in the user prompt.

    // 2. Form Data State (Hoisted here so it survives step changes) -> REPLACED BY VIEWMODEL OBSERVERS ABOVE
    
    // We retain `password` locally if not in VM -> Removed local password
    // var password by remember { mutableStateOf("") }
    
    // Colors
    val primaryBlue = Color(0xFF007AFF)
    val lightBlueIndicator = Color(0xFFD1E3F6)
    val backgroundColor = Color(0xFFF9F9F9)

    // Force status bar to be transparent with dark icons
    val systemUiController = rememberSystemUiController()
    val useDarkIcons = true

    SideEffect {
        systemUiController.setSystemBarsColor(
            color = Color.White,
            darkIcons = useDarkIcons
        )
    }

    // Button Logic
    // We allow clicking Next to trigger validation errors, so we don't strictly disable it for empty fields
    // except maybe ensuring basic interactions or we just let validateStepX handle it.
    // User wants errors to appear. So we should enable button and let validation show errors.
    
    val isNextEnabled = when(currentStep) {
        1 -> true 
        2 -> true 
        3 -> true 
        4 -> selectedSport.isNotEmpty() // Step 4 (Sport Selection) we keep restricted or validate on click? 
                                        // keeping it strict for now or could be lenient.
        else -> false
    }

    val buttonText = if (currentStep == 4) stringResource(R.string.action_sign_up) else stringResource(R.string.action_next)

    if (signUpState is Resource.Loading) {
        // Show the branded loader
        com.moveup.semicolonltd.presentation.sport_selection.SportLoaderScreen(
            onLoadingComplete = { 
                // We rely on signUpState changing to Success/Error to exit this screen.
                // The loader's internal timer might finish before the API, but we keep showing it 
                // (or it sits at 100%) until the API responds.
                // Alternatively, if the API is faster, this block disappears immediately.
            }
        )
    } else {
        Scaffold(
            modifier = Modifier.background(backgroundColor).systemBarsPadding(),
            containerColor = backgroundColor,
            topBar = {
                WizardTopBar(
                    currentStep = currentStep,
                    totalSteps = totalSteps,
                    onBackClick = {
                        if (currentStep > 1) currentStep-- else onBackClick()
                    },
                    activeColor = primaryBlue,
                    inactiveColor = lightBlueIndicator
                )
            },
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (currentStep > 1) {
                         androidx.compose.material3.OutlinedButton(
                            onClick = { currentStep-- },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            enabled = validationState !is Resource.Loading,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryBlue)
                        ) {
                            Text(stringResource(R.string.action_previous), style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Button(
                        onClick = {
                            if (currentStep < totalSteps) {
                                 // Combined Local + Remote Validation before moving next
                                if (currentStep == 1) {
                                    if (viewModel.validateStep1()) {
                                        viewModel.validateStep(1)
                                    }
                                } else if (currentStep == 2) {
                                    if (viewModel.validateStep3()) { // Local validation for Account Info (now Step 2)
                                        viewModel.validateStep(2) // Remote validation for Account Info
                                    }
                                } else {
                                    // Steps with only local or no validation (Step 3 now Skill/Image)
                                    currentStep++
                                }
                            } else {
                                // Submit on Step 4
                                 viewModel.signUp()
                            }
                        },
                        enabled = isNextEnabled && validationState !is Resource.Loading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryBlue,
                            disabledContainerColor = Color.Gray
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        if (validationState is Resource.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = buttonText,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    }
                }
    
            }
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    
                    // Dynamic Title
                    val titleText = if (currentStep == 4) stringResource(R.string.title_choose_sport) else stringResource(R.string.title_create_account)
                    
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.Black,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
    
                    // Animated Transitions between steps
                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                        label = "WizardStep"
                    ) { step ->
                        when (step) {
                            1 -> Step1Content(
                                firstName, { viewModel.updateFirstName(it) }, firstNameError,
                                lastName, { viewModel.updateLastName(it) }, lastNameError,
                                nickName, { viewModel.updateNickName(it) }, nickNameError,
                                phoneNumber, { viewModel.updatePhoneNumber(it) }, phoneError,
                                gender, { viewModel.updateGender(it) }, genderError,
                                nationality, { name, code -> viewModel.updateNationality(name, code) }, nationalityError,
                                countryCode,
                                onPhoneCountryCodeChange = { viewModel.updatePhoneCountryCode(it) }
                            )
                            2 -> Step3Content(
                                email, { viewModel.updateEmail(it) }, emailError,
                                password, { viewModel.updatePassword(it) }, passwordError,
                                dob, { viewModel.updateDateOfBirth(it) }, dobError,
                                position, { name, id -> viewModel.updatePosition(name, id) }, positionError,
                                location, { viewModel.updateLocation(it) }, locationError,
                                locations = locations,
                                onOpenMap = onNavigateToMap
                            )
                            3 -> Step2Content(
                                skillLevel, { viewModel.updateSkillLevel(it) }, skillLevelError,
                                imageUri, { viewModel.updateImageUri(it) }, imageError
                            )
                            4 -> { // Sport Selection
                                // Map Categories to SportOptions
                                val sports = remember(categories) {
                                    categories.map { category ->
                                        com.moveup.semicolonltd.presentation.sport_selection.SportOption(
                                            id = category.id.toString(),
                                            title = category.name,
                                            subtitle = context.getString(R.string.format_select_sport, category.name),
                                            emoji = "🏅",
                                            imageUrl = category.image,
                                            status = category.status
                                        )
                                    }
                                }
                                
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Title is now handled at the top
                                    sports.forEach { sport ->
                                        com.moveup.semicolonltd.presentation.sport_selection.SportItemCard(
                                            sport = sport,
                                            isSelected = selectedSport == sport.id,
                                            onSelect = { viewModel.updateSelectedSport(sport.id) }
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }
                                }
                            }
                        }
                    }
                    
                    // Add extra space at bottom for scrolling
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
        
        // Error Dialog
        ErrorDialog(
            showDialog = showErrorDialog,
            fieldName = errorFieldName,
            errorMessage = errorMessage,
            targetStep = errorStep,
            onDismiss = { showErrorDialog = false },
            onGoToField = { step ->
                currentStep = step
            }
        )
    }
}

@Composable
fun Step1Content(
    firstName: String, onFirstChange: (String) -> Unit, firstNameError: String? = null,
    lastName: String, onLastChange: (String) -> Unit, lastNameError: String? = null,
    nickName: String, onNickChange: (String) -> Unit, nickNameError: String? = null,
    phone: String, onPhoneChange: (String) -> Unit, phoneError: String? = null,
    gender: String, onGenderChange: (String) -> Unit, genderError: String? = null,
    nationality: String, onNationalityChange: (String, String) -> Unit, nationalityError: String? = null,
    countryCode: String = "",
    onPhoneCountryCodeChange: (String) -> Unit = {}
) {
    var showCountryPicker by remember { mutableStateOf(false) }

    if (showCountryPicker) {
        com.moveup.semicolonltd.presentation.auth.components.CountryPickerBottomSheet(
            onDismiss = { showCountryPicker = false },
            showDialCode = false,
            onCountrySelected = { country ->
                onNationalityChange(country.name, country.code)
                showCountryPicker = false
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Removed ProfileImageUpload from Step 1
        Spacer(modifier = Modifier.height(24.dp))
    
    Column { // Nested column for fields
        LabeledTextField(stringResource(R.string.label_first_name), stringResource(R.string.hint_first_name), firstName, onFirstChange, error = firstNameError)
        Spacer(modifier = Modifier.height(16.dp))

        LabeledTextField(stringResource(R.string.label_last_name), stringResource(R.string.hint_last_name), lastName, onLastChange, error = lastNameError)
        Spacer(modifier = Modifier.height(16.dp))


        LabeledTextField(stringResource(R.string.label_nick_name), stringResource(R.string.hint_nick_name), nickName, onNickChange, error = nickNameError)
        Spacer(modifier = Modifier.height(16.dp))

        // Custom Phone Number Field with Country Code
        // Default to Egypt or find best default
        var selectedCountry by remember { 
            mutableStateOf(CountryHelper.getCountries().find { it.code == "EG" } 
                ?: Country("Egypt", "EG", "🇪🇬", "+20")) 
        }
        var showCountryPickerSheet by remember { mutableStateOf(false) }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.label_phone_number),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val interactionSource = remember { MutableInteractionSource() }
            val isFocused by interactionSource.collectIsFocusedAsState()

            OutlinedTextField(
                value = phone,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() }) {
                        onPhoneChange(newValue)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text(stringResource(R.string.hint_phone_number)) },
                isError = phoneError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                interactionSource = interactionSource,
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
                            .height(56.dp) // Force height to match TextField default
                            .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                            .border(
                                width = if (phoneError != null || isFocused) 2.dp else 1.dp,
                                color = when {
                                    phoneError != null -> MaterialTheme.colorScheme.error
                                    isFocused -> Color(0xFF007AFF)
                                    else -> Color.LightGray.copy(alpha = 0.5f)
                                },
                                shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
                            )
                            .background(Color(0xFFF0F0F0))
                            .clickable { showCountryPickerSheet = true }
                            .padding(start = 8.dp),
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
                            contentDescription = stringResource(R.string.action_select_country),
                            tint = Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
            


            if (phoneError != null) {
                Text(
                    text = phoneError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                )
            }
        }

        if (showCountryPickerSheet) {
            CountryPickerBottomSheet(
                onDismiss = { showCountryPickerSheet = false },
                showDialCode = true,
                onCountrySelected = { country ->
                    selectedCountry = country
                    onPhoneCountryCodeChange(country.dialCode)
                    showCountryPickerSheet = false
                }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        val selectNationalityLabel = stringResource(R.string.hint_select_nationality)
        LabeledReadOnlyField(
            label = stringResource(R.string.label_nationality),
            value = nationality.ifEmpty { selectNationalityLabel },
            trailingContent = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray) },
            error = nationalityError,
            onClick = { showCountryPicker = true },
            leadingContent = if (countryCode.isNotEmpty()) {
                {
                    val context = LocalContext.current
                    coil.compose.SubcomposeAsyncImage(
                        model = coil.request.ImageRequest.Builder(context)
                            .data("https://flagcdn.com/${countryCode.lowercase()}.svg")
                            .decoderFactory(coil.decode.SvgDecoder.Factory())
                            .crossfade(true)
                            .build(),
                        contentDescription = stringResource(R.string.desc_flag),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        loading = {
                            com.moveup.semicolonltd.presentation.common.ShimmerBox(
                                modifier = Modifier.fillMaxSize()
                            )
                        },
                        error = {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = stringResource(R.string.desc_no_flag),
                                tint = Color.Gray.copy(alpha = 0.5f)
                            )
                        }
                    )
                }
            } else null
        )


        Spacer(modifier = Modifier.height(20.dp))

        // Gender Section
        Text(
            text = stringResource(R.string.label_gender),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Option 1: Women
            RadioButton(
                selected = gender == "Women",
                onClick = { onGenderChange("Women") },
                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF007AFF))
            )
            Text(
                text = stringResource(R.string.gender_women),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier
                    .clickable { onGenderChange("Women") }
                    .padding(end = 32.dp)
            )

            // Option 2: Men (Using Spacer to push it slightly or just next to it)
            Spacer(modifier = Modifier.width(16.dp))

            RadioButton(
                selected = gender == "Men",
                onClick = { onGenderChange("Men") },
                colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF007AFF))
            )
            Text(
                text = stringResource(R.string.gender_men),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.clickable { onGenderChange("Men") }
            )
        }
        
        if (genderError != null) {
            Text(
                text = genderError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step2Content(
    skillLevel: Float,
    onSkillChange: (Float) -> Unit,
    skillLevelError: String? = null,
    imageUri: android.net.Uri?, 
    onImageChange: (android.net.Uri?) -> Unit,
    imageError: String? = null
) {
    // 1. Get the Context and Vibrator
    val context = LocalContext.current
    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(20.dp))

        // --- Profile Picture Section (Moved back to Step 2) ---
        ProfileImageUpload(
            initialImageUri = imageUri,
            onImageSelected = onImageChange
        )
        
        if (imageError != null) {
            Text(
                text = imageError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(60.dp))

        // --- Slider Section ---
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.label_self_ranking), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.label_skill_level_1), color = Color.Gray)
                Text(stringResource(R.string.label_skill_level_10), color = Color.Gray)
            }

            // Custom Slider Container with Moving Tooltip
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val maxWidth = constraints.maxWidth.toFloat()
                
                Column {
                    com.moveup.semicolonltd.presentation.auth.components.SoccerSlider(
                        value = skillLevel,
                        onValueChange = { newValue ->
                            // Vibration Logic
                            if (newValue.toInt() != skillLevel.toInt()) {
                                if (Build.VERSION.SDK_INT >= 26) {
                                    vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                                } else {
                                    @Suppress("DEPRECATION")
                                    vibrator.vibrate(50)
                                }
                            }
                            onSkillChange(newValue)
                        }
                    )

                    // Dynamic Tooltip Logic
                    val density = androidx.compose.ui.platform.LocalDensity.current
                    val tooltipWidth = 110.dp
                    val thumbSize = 32.dp
                    
                    val tooltipWidthPx = with(density) { tooltipWidth.toPx() }
                    val thumbSizePx = with(density) { thumbSize.toPx() }
                    
                    // Approximate thumb center position
                    val fraction = (skillLevel - 1f) / 9f
                    // Center of thumb moves from roughly thumbSize/2 to maxWidth - thumbSize/2
                    val thumbCenterPx = fraction * (maxWidth - thumbSizePx) + (thumbSizePx / 2)
                    
                    val idealTooltipX = thumbCenterPx - (tooltipWidthPx / 2)
                    
                    // Clamp to prevent going off-screen
                    val clampedTooltipX = idealTooltipX.coerceIn(0f, maxWidth - tooltipWidthPx)
                    
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(x = clampedTooltipX.toInt(), y = 0) }
                            .width(tooltipWidth)
                            .padding(top = 16.dp), // Add spacing from slider
                        contentAlignment = Alignment.Center
                    ) {
                        // Tooltip Background & Shape
                         Box(
                            
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp) // Increased height to accommodate arrow
                                .clip(TooltipShape(cornerRadius = 16f, arrowHeight = 20f, arrowWidth = 30f))
                                .background(Color(0xFFFFD740)), // Yellow
                            contentAlignment = Alignment.Center
                        ) {
                            val category = when(skillLevel.toInt()) {
                                in 1..3 -> "Casual"
                                in 4..7 -> "Amateur"
                                else -> "Pro"
                            }
                            val label = "$category (${skillLevel.toInt()})"
                            Text(
                                text = label, 
                                color = Color.White, 
                                fontSize = 12.sp, 
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 12.dp) // Offset text to be inside the box part, not arrow
                            )
                        }
                        
                        // Optional: Small triangle/arrow pointing up could be added here if part of "TooltipShape" previously
                    }
                }
            }
            
            if (skillLevelError != null) {
                Text(
                    text = skillLevelError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}


// --- STEP 3: DETAILS ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step3Content(
    email: String, onEmailChange: (String) -> Unit, emailError: String? = null,
    password: String, onPasswordChange: (String) -> Unit, passwordError: String? = null,
    dob: String, onDobChange: (String) -> Unit, dobError: String? = null,
    position: String, onPosChange: (String, Int?) -> Unit, positionError: String? = null,
    location: String, onLocChange: (String) -> Unit, locationError: String? = null,
    locations: List<com.moveup.semicolonltd.data.remote.dto.LocationItemDto>,
    onOpenMap: () -> Unit
) {
    Column {
        LabeledTextField(stringResource(R.string.label_email), stringResource(R.string.hint_email), email, onEmailChange, KeyboardType.Email, error = emailError)
        
        Spacer(modifier = Modifier.height(16.dp))

        PasswordTextField(stringResource(R.string.label_password), password, onPasswordChange, error = passwordError)

        Spacer(modifier = Modifier.height(16.dp))
        
        // Date Picker Field
        val calendarState = rememberUseCaseState()

        CalendarDialog(
            state = calendarState,
            config = CalendarConfig(
                yearSelection = true,
                monthSelection = true,
                style = com.maxkeppeler.sheets.calendar.models.CalendarStyle.MONTH,
                boundary = java.time.LocalDate.of(1960, 1, 1)..java.time.LocalDate.of(2020, 12, 31)
            ),
            selection = CalendarSelection.Date { date ->
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                onDobChange(date.format(formatter))
            }
        )
        
        val hintDob = stringResource(R.string.hint_dob)
        LabeledReadOnlyField(
             label = stringResource(R.string.label_dob), 
             value = dob.ifEmpty { hintDob }, 
             leadingContent = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.Gray) }, 
             error = dobError
        ) {
            calendarState.show()
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bottom Sheet: Position (Replaced Dropdown)
        var showBottomSheet by remember { mutableStateOf(false) }
        val sheetState = androidx.compose.material3.rememberModalBottomSheetState()
        
        if (showBottomSheet) {
            androidx.compose.material3.ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_select_position),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    if (locations.isEmpty()) {
                        Text(stringResource(R.string.msg_loading_positions), modifier = Modifier.padding(16.dp))
                    } else {
                        androidx.compose.foundation.lazy.LazyColumn {
                            items(locations.size) { index ->
                                val loc = locations[index]
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onPosChange(loc.name, loc.id)
                                            showBottomSheet = false
                                        }
                                        .padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = loc.name, style = MaterialTheme.typography.bodyLarge)
                                }
                                androidx.compose.material3.HorizontalDivider(color = Color.LightGray.copy(alpha=0.5f))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
        
        val hintSelectPosition = stringResource(R.string.hint_select_position)
        LabeledReadOnlyField(
            label = stringResource(R.string.label_preferred_position), 
            value = position.ifEmpty { hintSelectPosition }, 
            trailingContent = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray) }, 
            error = positionError
        ) {
            showBottomSheet = true
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        // Location Map Picker
        val hintSelectLocation = stringResource(R.string.hint_select_location)
        LabeledReadOnlyField(
            label = stringResource(R.string.label_location),
            value = location.ifEmpty { hintSelectLocation },
            trailingContent = { 
                Icon(
                    painter = painterResource(id = R.drawable.location),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp)
                ) 
            },
            error = locationError,
            onClick = onOpenMap // Assuming map navigation
        )
    }
}

// --- REUSABLE COMPONENTS ---

@Composable
fun WizardTopBar(currentStep: Int, totalSteps: Int, onBackClick: () -> Unit, activeColor: Color, inactiveColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
        }
        Spacer(modifier = Modifier.weight(1f))
        
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(totalSteps) { index ->
                val step = index + 1
                val color = if (step <= currentStep) activeColor else inactiveColor
                Box(modifier = Modifier.width(24.dp).height(4.dp).clip(RoundedCornerShape(2.dp)).background(color))
            }
        }
        Spacer(modifier = Modifier.weight(1.4f))
    }
}

@Composable
fun LabeledTextField(label: String, placeholder: String, value: String, onValueChange: (String) -> Unit, keyboardType: KeyboardType = KeyboardType.Text, error: String? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            isError = error != null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF007AFF), unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun PasswordTextField(label: String, value: String, onValueChange: (String) -> Unit, error: String? = null) {
    var passwordVisible by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = value, 
            onValueChange = onValueChange,
            placeholder = { Text(stringResource(R.string.hint_password), color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
            isError = error != null,
            trailingIcon = {
                val actionHidePassword = stringResource(R.string.action_hide_password)
                val actionShowPassword = stringResource(R.string.action_show_password)
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        painter = painterResource(
                            id = if (passwordVisible) android.R.drawable.ic_menu_view else android.R.drawable.ic_secure
                        ),
                        contentDescription = if (passwordVisible) actionHidePassword else actionShowPassword,
                        tint = Color.Gray
                    )
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF007AFF), unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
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
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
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
                disabledContainerColor = Color.White, disabledBorderColor = Color.LightGray.copy(alpha = 0.5f),
                disabledTextColor = Color.Black,
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(label: String, options: List<String>, selectedOption: String, onOptionSelected: (String) -> Unit) {
    // Kept for backward compatibility if used elsewhere, or delete if unused. 
    // Currently only Position was using it, but maybe safer to keep or just redefine inside Step3Content logic above.
    // I replaced the usage in Step3Content with inline logic for locations.
    var expanded by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
        
        val hintSelect = stringResource(R.string.hint_select)
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = selectedOption.ifEmpty { hintSelect },
                onValueChange = {},
                readOnly = true,
                trailingIcon = { 
                    Icon(if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, contentDescription = null) 
                },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF007AFF), unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                )
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileImageUpload(
    initialImageUri: android.net.Uri?,
    onImageSelected: (android.net.Uri?) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        onImageSelected(uri)
    }

    Box(
        contentAlignment = Alignment.BottomEnd,
        modifier = Modifier
    )
    {
        // The Main Profile Image
        val painter = if (initialImageUri != null) {
            rememberAsyncImagePainter(initialImageUri)
        } else {
            painterResource(id = R.drawable.profileimgsignup)
        }

        Image(
            painter = painter,
            contentDescription = stringResource(R.string.desc_profile_picture),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .border(2.dp, Color(0xFF007AFF).copy(alpha = 0.5f), CircleShape)
                .clickable { launcher.launch("image/*") }
        )

        // The Camera Icon Badge
        Box(
            modifier = Modifier
                .offset(x = (-4).dp, y = (-4).dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFD740))
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = stringResource(R.string.action_edit_photo),
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    SignUpScreen(onBackClick = {}, onNavigateToNext = {}, onNavigateToMap = {})
}

@Composable
fun ErrorDialog(
    showDialog: Boolean,
    fieldName: String,
    errorMessage: String,
    targetStep: Int,
    onDismiss: () -> Unit,
    onGoToField: (Int) -> Unit
) {
    if (showDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismiss,
            icon = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFEBEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "⚠️",
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.title_validation_error),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F)
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (fieldName != "General" && fieldName != "Generic") {
                        Text(
                            text = fieldName.replace("_", " ")
                                .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismiss()
                        onGoToField(targetStep)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF007AFF)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(stringResource(R.string.action_ok), color = Color.White)
                }
            },
            dismissButton = {}, // Hide dismiss button by passing empty lambda
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
// --- SHAPES ---

class TooltipShape(
    private val cornerRadius: Float = 16f,
    private val arrowHeight: Float = 20f,
    private val arrowWidth: Float = 30f
) : androidx.compose.ui.graphics.Shape {
    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: androidx.compose.ui.unit.LayoutDirection,
        density: androidx.compose.ui.unit.Density
    ): androidx.compose.ui.graphics.Outline {
        return androidx.compose.ui.graphics.Outline.Generic(androidx.compose.ui.graphics.Path().apply {
            val width = size.width
            val height = size.height

            // Start from top-left (skipping arrow area initially)
            moveTo(cornerRadius, arrowHeight)
            
            // Top Line (Left part)
            lineTo((width / 2) - (arrowWidth / 2), arrowHeight)
            
            // Arrow (pointing up)
            lineTo(width / 2, 0f)
            lineTo((width / 2) + (arrowWidth / 2), arrowHeight)
            
            // Top Line (Right part)
            lineTo(width - cornerRadius, arrowHeight)
            
            // Top-Right Corner
            quadraticBezierTo(width, arrowHeight, width, arrowHeight + cornerRadius)
            
            // Right Line
            lineTo(width, height - cornerRadius)
            
            // Bottom-Right Corner
            quadraticBezierTo(width, height, width - cornerRadius, height)
            
            // Bottom Line
            lineTo(cornerRadius, height)
            
            // Bottom-Left Corner
            quadraticBezierTo(0f, height, 0f, height - cornerRadius)
            
            // Left Line
            lineTo(0f, arrowHeight + cornerRadius)
            
            // Top-Left Corner
            quadraticBezierTo(0f, arrowHeight, cornerRadius, arrowHeight)
            
            close()
        })
    }
}
