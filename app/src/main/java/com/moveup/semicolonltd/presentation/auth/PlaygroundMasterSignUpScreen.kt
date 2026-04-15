package com.moveup.semicolonltd.presentation.auth

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.maxkeppeker.sheets.core.models.base.rememberUseCaseState
import com.maxkeppeler.sheets.calendar.CalendarDialog
import com.maxkeppeler.sheets.calendar.models.CalendarConfig
import com.maxkeppeler.sheets.calendar.models.CalendarSelection
import com.moveup.semicolonltd.R
import com.moveup.semicolonltd.core.util.Resource
import com.moveup.semicolonltd.presentation.auth.components.CountryPickerBottomSheet
import com.moveup.semicolonltd.core.util.CountryHelper
import com.moveup.semicolonltd.core.util.Country
import java.time.format.DateTimeFormatter

@Composable
fun PlaygroundMasterWizard(
    onBackClick: () -> Unit,
    onNavigateToNext: (String) -> Unit,
    onNavigateToMap: () -> Unit,
    navController: androidx.navigation.NavController? = null,
    viewModel: SignUpViewModel
) {
    // Collect ViewModel State for Manager
    val firstName by viewModel.firstName.collectAsState()
    val lastName by viewModel.lastName.collectAsState()
    val email by viewModel.email.collectAsState()
    val password by viewModel.password.collectAsState()
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val phoneCountryCode by viewModel.phoneCountryCode.collectAsState()
    val nationality by viewModel.nationality.collectAsState()
    val countryCode by viewModel.countryCode.collectAsState()
    val dob by viewModel.dateOfBirth.collectAsState()
    val imageUri by viewModel.imageUri.collectAsState()

    val playgroundName by viewModel.playgroundName.collectAsState()
    val playgroundLocation by viewModel.playgroundLocation.collectAsState()
    val playgroundPhone by viewModel.playgroundPhone.collectAsState()
    val playgroundPhoneCountryCode by viewModel.playgroundPhoneCountryCode.collectAsState()

    // Validation Errors
    val firstNameError by viewModel.firstNameError.collectAsState()
    val lastNameError by viewModel.lastNameError.collectAsState()
    val emailError by viewModel.emailError.collectAsState()
    val passwordError by viewModel.passwordError.collectAsState()
    val phoneError by viewModel.phoneError.collectAsState()
    val dobError by viewModel.dobError.collectAsState()
    val nationalityError by viewModel.nationalityError.collectAsState()
    val imageError by viewModel.imageError.collectAsState()
    val playgroundNameError by viewModel.playgroundNameError.collectAsState()
    val playgroundLocationError by viewModel.playgroundLocationError.collectAsState()
    val playgroundPhoneError by viewModel.playgroundPhoneError.collectAsState()

    // Sport Selection
    val categories by viewModel.categories.collectAsState()
    val selectedSport by viewModel.selectedSport.collectAsState()

    val signUpState by viewModel.signUpState.collectAsState()
    val validationState by viewModel.validationState.collectAsState()

    var currentStep by rememberSaveable { mutableIntStateOf(1) }
    val totalSteps = 4

    // Dialog State
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorFieldName by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var errorStep by remember { mutableIntStateOf(1) }
    val context = LocalContext.current

    val primaryBlue = Color(0xFF007AFF)
    val lightBlueIndicator = Color(0xFFD1E3F6)
    val backgroundColor = Color(0xFFF9F9F9)

    // Observe Location Result from Map Screen
    val savedStateHandle = navController?.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(savedStateHandle) {
        savedStateHandle?.getLiveData<String>("location_result")?.observeForever { result ->
            if (result.isNotEmpty()) {
                if (currentStep == 3) {
                    viewModel.updatePlaygroundLocation(result)
                }
                savedStateHandle.remove<String>("location_result")
            }
        }
    }

    // Handle API Response
    LaunchedEffect(signUpState) {
        when(val state = signUpState) {
            is Resource.Success -> {
                Toast.makeText(context, state.data?.message ?: context.getString(R.string.msg_sign_up_successful), Toast.LENGTH_SHORT).show()
                viewModel.resetSignUpState()
                onNavigateToNext(email)
            }
            is Resource.Error -> {
                val errors = state.data?.error
                if (!errors.isNullOrEmpty()) {
                    val firstError = errors.entries.first()
                    errorFieldName = firstError.key
                    val rawValue = firstError.value
                    errorMessage = when (rawValue) {
                        is List<*> -> rawValue.firstOrNull()?.toString() ?: "Unknown error"
                        else -> rawValue.toString()
                    }
                    errorStep = currentStep
                    showErrorDialog = true
                } else {
                    errorFieldName = "General"
                    errorMessage = state.data?.message ?: state.message ?: "Unexpected error occurred"
                    errorStep = currentStep
                    showErrorDialog = true
                }
                viewModel.resetSignUpState()
            }
            else -> {}
        }
    }

    // Handle Validation Response (Local checks for Manager)
    LaunchedEffect(validationState) {
        when(val state = validationState) {
            is Resource.Success -> {
                if (currentStep < totalSteps) {
                    currentStep++
                }
                viewModel.resetValidationState()
            }
            is Resource.Error -> {
                viewModel.resetValidationState()
            }
            else -> {}
        }
    }
    
    val isNextEnabled = when(currentStep) {
        1 -> true // Image is optional or validated later
        2 -> true 
        3 -> true 
        4 -> selectedSport.isNotEmpty()
        else -> false
    }

    val buttonText = if (currentStep == 4) stringResource(R.string.action_sign_up) else stringResource(R.string.action_next)

    if (signUpState is Resource.Loading) {
        com.moveup.semicolonltd.presentation.sport_selection.SportLoaderScreen(onLoadingComplete = {})
    } else {
        Scaffold(
            modifier = Modifier.background(backgroundColor).systemBarsPadding(),
            containerColor = backgroundColor,
            topBar = {
                WizardTopBar(currentStep = currentStep, totalSteps = totalSteps, onBackClick = {
                    if (currentStep > 1) currentStep-- else onBackClick()
                }, activeColor = primaryBlue, inactiveColor = lightBlueIndicator)
            },
            bottomBar = {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryBlue)
                        ) {
                            Text(stringResource(R.string.action_previous), style = MaterialTheme.typography.titleMedium)
                        }
                    }

                    Button(
                        onClick = {
                            if (currentStep < totalSteps) {
                                when (currentStep) {
                                    1 -> {
                                        // Step 1: Personal Info
                                        if (viewModel.validateManagerStep1()) { // Local validation for personal info
                                            viewModel.validateStep(1) // Remote validation
                                        }
                                    }
                                    2 -> {
                                        // Step 2: Playground Info
                                        if (viewModel.validatePlaygroundStep()) {
                                            currentStep++
                                        }
                                    }
                                    3 -> currentStep++ // Image is optional
                                    else -> currentStep++
                                }
                            } else {
                                viewModel.signUp()
                            }
                        },
                        enabled = isNextEnabled && validationState !is Resource.Loading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        if (validationState is Resource.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(buttonText, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        }
                    }
                }
            }
        ) { paddingValues ->
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState())
                ) {
                    val titleText = if (currentStep == 4) stringResource(R.string.title_choose_sport) else stringResource(R.string.title_create_account)
                    Text(text = titleText, style = MaterialTheme.typography.headlineSmall, color = Color.Black, modifier = Modifier.padding(vertical = 24.dp))

                    AnimatedContent(
                        targetState = currentStep,
                        transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                        label = "WizardStep"
                    ) { step ->
                        when (step) {
                            1 -> MasterStep2Content(
                                email, { viewModel.updateEmail(it) }, emailError,
                                password, { viewModel.updatePassword(it) }, passwordError,
                                firstName, { viewModel.updateFirstName(it) }, firstNameError,
                                lastName, { viewModel.updateLastName(it) }, lastNameError,
                                phoneNumber, { viewModel.updatePhoneNumber(it) }, phoneError,
                                nationality, countryCode, { name, code -> viewModel.updateNationality(name, code) }, nationalityError,
                                dob, { viewModel.updateDateOfBirth(it) }, dobError,
                                onPhoneCountryCodeChange = { viewModel.updatePhoneCountryCode(it) }
                            )
                            2 -> MasterStep3Content(
                                playgroundName, { viewModel.updatePlaygroundName(it) }, playgroundNameError,
                                playgroundLocation, { viewModel.updatePlaygroundLocation(it) }, playgroundLocationError,
                                playgroundPhone, { viewModel.updatePlaygroundPhone(it) }, playgroundPhoneError,
                                onOpenMap = onNavigateToMap,
                                onPhoneCountryCodeChange = { viewModel.updatePlaygroundPhoneCountryCode(it) }
                            )
                            3 -> MasterStep1Content(imageUri, { viewModel.updateImageUri(it) }, imageError)
                            4 -> {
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
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
        
        ErrorDialog(
            showDialog = showErrorDialog,
            fieldName = errorFieldName,
            errorMessage = errorMessage,
            targetStep = errorStep,
            onDismiss = { showErrorDialog = false },
            onGoToField = { currentStep = it }
        )
    }
}

@Composable
fun MasterStep1Content(
    imageUri: android.net.Uri?,
    onImageChange: (android.net.Uri?) -> Unit,
    imageError: String?
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(20.dp))
        ProfileImageUpload(initialImageUri = imageUri, onImageSelected = onImageChange)
        if (imageError != null) {
            Text(text = imageError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasterStep2Content(
    email: String, onEmailChange: (String) -> Unit, emailError: String?,
    password: String, onPasswordChange: (String) -> Unit, passwordError: String?,
    firstName: String, onFirstChange: (String) -> Unit, firstNameError: String?,
    lastName: String, onLastChange: (String) -> Unit, lastNameError: String?,
    phone: String, onPhoneChange: (String) -> Unit, phoneError: String?,
    nationality: String, countryCode: String, onNationalityChange: (String, String) -> Unit, nationalityError: String?,
    dob: String, onDobChange: (String) -> Unit, dobError: String?,
    onPhoneCountryCodeChange: (String) -> Unit
) {
    var showCountryPicker by remember { mutableStateOf(false) }

    if (showCountryPicker) {
        CountryPickerBottomSheet(
            onDismiss = { showCountryPicker = false },
            showDialCode = false,
            onCountrySelected = { country ->
                onNationalityChange(country.name, country.code)
                showCountryPicker = false
            }
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        LabeledTextField(stringResource(R.string.label_email), stringResource(R.string.hint_email), email, onEmailChange, KeyboardType.Email, error = emailError)
        Spacer(modifier = Modifier.height(16.dp))
        
        PasswordTextField(stringResource(R.string.label_password), password, onPasswordChange, error = passwordError)
        Spacer(modifier = Modifier.height(16.dp))

        LabeledTextField(stringResource(R.string.label_first_name), stringResource(R.string.hint_first_name), firstName, onFirstChange, error = firstNameError)
        Spacer(modifier = Modifier.height(16.dp))

        LabeledTextField(stringResource(R.string.label_last_name), stringResource(R.string.hint_last_name), lastName, onLastChange, error = lastNameError)
        Spacer(modifier = Modifier.height(16.dp))

        PhoneTextField(
            label = stringResource(R.string.label_phone_number),
            value = phone,
            onValueChange = onPhoneChange,
            error = phoneError,
            onPhoneCountryCodeChange = onPhoneCountryCodeChange
        )
        Spacer(modifier = Modifier.height(16.dp))

        val selectNationalityLabel = stringResource(R.string.hint_select_nationality)
        LabeledReadOnlyField(
            label = stringResource(R.string.label_nationality),
            value = nationality.ifEmpty { selectNationalityLabel },
            trailingContent = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.Gray) },
            error = nationalityError,
            onClick = { showCountryPicker = true }
        )
        Spacer(modifier = Modifier.height(16.dp))

        val calendarState = rememberUseCaseState()
        CalendarDialog(
            state = calendarState,
            config = CalendarConfig(
                yearSelection = true,
                monthSelection = true,
                boundary = java.time.LocalDate.of(1960, 1, 1)..java.time.LocalDate.of(2020, 12, 31)
            ),
            selection = CalendarSelection.Date { date ->
                onDobChange(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
            }
        )
        LabeledReadOnlyField(
             label = stringResource(R.string.label_dob), 
             value = dob.ifEmpty { stringResource(R.string.hint_dob) }, 
             leadingContent = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.Gray) }, 
             error = dobError
        ) { calendarState.show() }
    }
}

@Composable
fun MasterStep3Content(
    playgroundName: String, onNameChange: (String) -> Unit, nameError: String?,
    playgroundLocation: String, onLocChange: (String) -> Unit, locError: String?,
    playgroundPhone: String, onPhoneChange: (String) -> Unit, phoneError: String?,
    onOpenMap: () -> Unit,
    onPhoneCountryCodeChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        LabeledTextField(stringResource(R.string.label_playground_name), stringResource(R.string.hint_playground_name), playgroundName, onNameChange, error = nameError)
        Spacer(modifier = Modifier.height(16.dp))

        LabeledReadOnlyField(
            label = stringResource(R.string.label_playground_location),
            value = playgroundLocation.ifEmpty { stringResource(R.string.hint_select_on_map) },
            trailingContent = { 
                Icon(Icons.Default.Map, contentDescription = null, tint = Color.Gray) 
            },
            error = locError,
            onClick = onOpenMap 
        )
        Spacer(modifier = Modifier.height(16.dp))

        PhoneTextField(
            label = stringResource(R.string.label_playground_phone_full),
            value = playgroundPhone,
            onValueChange = onPhoneChange,
            error = phoneError,
            onPhoneCountryCodeChange = onPhoneCountryCodeChange
        )
    }
}

@Composable
fun PhoneTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String? = null,
    onPhoneCountryCodeChange: (String) -> Unit
) {
    var selectedCountry by remember { 
        mutableStateOf(CountryHelper.getCountries().find { it.code == "EG" } 
            ?: Country("Egypt", "EG", "🇪🇬", "+20")) 
    }
    var showCountryPickerSheet by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        val interactionSource = remember { MutableInteractionSource() }
        val isFocused by interactionSource.collectIsFocusedAsState()

        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                if (newValue.all { it.isDigit() }) {
                    onValueChange(newValue)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            placeholder = { Text(stringResource(R.string.hint_phone_number)) },
            isError = error != null,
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
                        .height(56.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                        .border(
                            width = if (error != null || isFocused) 2.dp else 1.dp,
                            color = when {
                                error != null -> MaterialTheme.colorScheme.error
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

        if (error != null) {
            Text(
                text = error,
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
}
