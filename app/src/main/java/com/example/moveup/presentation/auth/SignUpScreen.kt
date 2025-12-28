package com.example.moveup.presentation.auth

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.example.moveup.R
import com.example.moveup.core.util.Resource
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import com.maxkeppeker.sheets.core.models.base.rememberUseCaseState
import com.maxkeppeler.sheets.calendar.CalendarDialog
import com.maxkeppeler.sheets.calendar.models.CalendarConfig
import com.maxkeppeler.sheets.calendar.models.CalendarSelection
import java.time.format.DateTimeFormatter

// --- MAIN SCREEN (THE WIZARD) ---
@Composable
fun SignUpScreen(
    onBackClick: () -> Unit,
    onNavigateToNext: (String) -> Unit,
    onNavigateToMap: () -> Unit,
    navController: androidx.navigation.NavController? = null,
    viewModel: SignUpViewModel = hiltViewModel()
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
    val imageUri by viewModel.imageUri.collectAsState()
    
    val locations by viewModel.locations.collectAsState()
    
    val signUpState by viewModel.signUpState.collectAsState()
    val context = LocalContext.current

    // Handle API Response
    LaunchedEffect(signUpState) {
        when(val state = signUpState) {
            is Resource.Success -> {
                Toast.makeText(context, state.data?.message ?: "Sign up successful", Toast.LENGTH_SHORT).show()
                viewModel.resetSignUpState()
                onNavigateToNext(email) 
            }
            is Resource.Error -> {
                val errorMsg = state.message ?: "An unknown error occurred"
                // If there are detailed errors map, we could show them, but for now simple Toast
                val detailedErrors = state.data?.error?.values?.joinToString("\n") 
                Toast.makeText(context, detailedErrors ?: errorMsg, Toast.LENGTH_LONG).show()
                viewModel.resetSignUpState()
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

    // 1. Wizard State
    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 3
    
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
    val isNextEnabled = when(currentStep) {
        1 -> firstName.isNotEmpty() && lastName.isNotEmpty() && phoneNumber.isNotEmpty() && password.isNotEmpty()
        2 -> true // Skill slider always has a value
        3 -> email.isNotEmpty() && dob.isNotEmpty() && position.isNotEmpty()
        else -> false
    }

    val buttonText = if (currentStep == 3) "Sign Up" else "Next"

    Scaffold(
        modifier = Modifier.background(Color.White).systemBarsPadding(),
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
            Button(
                onClick = {
                    if (currentStep < totalSteps) {
                        currentStep++
                    } else {
                        viewModel.signUp()
                    }
                },
                enabled = isNextEnabled,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    disabledContainerColor = Color.Gray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .height(56.dp)
            ) {
                Text(
                    text = buttonText,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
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
                
                Text(
                    text = "Create an Account !",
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
                            firstName, { viewModel.updateFirstName(it) },
                            lastName, { viewModel.updateLastName(it) },
                            nickName, { viewModel.updateNickName(it) },
                            phoneNumber, { viewModel.updatePhoneNumber(it) },
                            password, { viewModel.updatePassword(it) },
                            gender, { viewModel.updateGender(it) }
                        )
                        2 -> Step2Content(
                            skillLevel, { viewModel.updateSkillLevel(it) },
                            imageUri, { viewModel.updateImageUri(it) }
                        )
                        3 -> Step3Content(
                            email, { viewModel.updateEmail(it) }, 
                            dob, { viewModel.updateDateOfBirth(it) }, 
                            position, { name, id -> viewModel.updatePosition(name, id) }, 
                            location, { viewModel.updateLocation(it) },
                            locations = locations,
                            onOpenMap = onNavigateToMap
                        )
                    }
                }
                
                // Add extra space at bottom for scrolling
                Spacer(modifier = Modifier.height(100.dp))
            }
            
            // Loading Indicator
            if (signUpState is Resource.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = primaryBlue
                )
            }
        }
    }
}

@Composable
fun Step1Content(
    firstName: String, onFirstChange: (String) -> Unit,
    lastName: String, onLastChange: (String) -> Unit,
    nickName: String, onNickChange: (String) -> Unit,
    phone: String, onPhoneChange: (String) -> Unit,
    password: String, onPasswordChange: (String) -> Unit,
    gender: String, onGenderChange: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Removed ProfileImageUpload from Step 1
        Spacer(modifier = Modifier.height(24.dp))
    
    Column { // Nested column for fields
        LabeledTextField("First Name", "Enter Your First Name", firstName, onFirstChange)
        Spacer(modifier = Modifier.height(16.dp))

        LabeledTextField("Last Name", "Enter Your Last Name", lastName, onLastChange)
        Spacer(modifier = Modifier.height(16.dp))

        LabeledTextField("Nick Name", "Enter Your Nick Name", nickName, onNickChange)
        Spacer(modifier = Modifier.height(16.dp))

        LabeledTextField("Phone Number", "Enter Your Phone Number", phone, onPhoneChange, KeyboardType.Phone)
        Spacer(modifier = Modifier.height(16.dp))

        PasswordTextField("Password", password, onPasswordChange)
        Spacer(modifier = Modifier.height(20.dp))

        // Gender Section
        Text(
            text = "Gender",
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
                text = "Women",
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
                text = "Men",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.clickable { onGenderChange("Men") }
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
    imageUri: android.net.Uri?, 
    onImageChange: (android.net.Uri?) -> Unit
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

        Spacer(modifier = Modifier.height(60.dp))

        // --- Slider Section ---
        Column(modifier = Modifier.fillMaxWidth()) {

            // "Self-Ranking" Label
            Text(
                text = "Self-Ranking",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // "skill level" text row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "skill level 1",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                )
                Text(
                    text = "skill level 10",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // The Slider with Your Functionality
            Slider(
                value = skillLevel,
                onValueChange = { newValue ->
                    // 2. Check logic: Did we cross a number? (Your Logic)
                    if (newValue.toInt() != skillLevel.toInt()) {
                        // 3. Trigger Native Vibration (Your Logic)
                        if (Build.VERSION.SDK_INT >= 26) {
                            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator.vibrate(50)
                        }
                    }
                    onSkillChange(newValue)
                },
                valueRange = 1f..10f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.Transparent, // Transparent because we use a custom thumb
                    activeTrackColor = Color(0xFF007AFF), // Blue active
                    inactiveTrackColor = Color(0xFFFFE082).copy(alpha = 0.5f) // Light yellow inactive
                ),
                thumb = {
                    // Custom Football Thumb
                    Image(
                        painter = painterResource(R.drawable.football),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        }
    }


// --- STEP 3: DETAILS ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step3Content(
    email: String, onEmailChange: (String) -> Unit,
    dob: String, onDobChange: (String) -> Unit,
    position: String, onPosChange: (String, Int?) -> Unit,
    location: String, onLocChange: (String) -> Unit,
    locations: List<com.example.moveup.data.remote.dto.LocationItemDto>,
    onOpenMap: () -> Unit
) {
    Column {
        LabeledTextField("E-mail Address", "Enter email address", email, onEmailChange, KeyboardType.Email)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Date Picker Field
        val calendarState = rememberUseCaseState()

        CalendarDialog(
            state = calendarState,
            config = CalendarConfig(
                yearSelection = true,
                monthSelection = true,
                style = com.maxkeppeler.sheets.calendar.models.CalendarStyle.MONTH,
            ),
            selection = CalendarSelection.Date { date ->
                val formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")
                onDobChange(date.format(formatter))
            }
        )
        
        LabeledReadOnlyField("Date of Birth", dob.ifEmpty { "DD-MM-YYYY" }, Icons.Default.CalendarToday) {
            calendarState.show()
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dropdown: Position (Dynamic)
        var expanded by remember { mutableStateOf(false) }
        
        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Preferred Position", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
            
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = position.ifEmpty { "Select Position..." },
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
                    if (locations.isEmpty()) {
                         DropdownMenuItem(
                            text = { Text("Loading...") },
                            onClick = { }
                        )
                    } else {
                        locations.forEach { loc ->
                            DropdownMenuItem(
                                text = { Text(loc.name) },
                                onClick = {
                                    onPosChange(loc.name, loc.id)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        // Location Map Picker
        LabeledReadOnlyField("Location", location.ifEmpty { "Select on Map" }, Icons.Default.KeyboardArrowDown) {
            onOpenMap()
        }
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
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
fun LabeledTextField(label: String, placeholder: String, value: String, onValueChange: (String) -> Unit, keyboardType: KeyboardType = KeyboardType.Text) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF007AFF), unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
fun PasswordTextField(label: String, value: String, onValueChange: (String) -> Unit) {
    var passwordVisible by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = value, 
            onValueChange = onValueChange,
            placeholder = { Text("Enter password", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        painter = painterResource(
                            id = if (passwordVisible) android.R.drawable.ic_menu_view else android.R.drawable.ic_secure
                        ),
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = Color.Gray
                    )
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF007AFF), unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
            )
        )
    }
}

@Composable
fun LabeledReadOnlyField(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = value, onValueChange = {},
            readOnly = true,
            leadingIcon = { Icon(icon, contentDescription = null, tint = Color.Gray) },
            modifier = Modifier.fillMaxWidth().clickable { onClick() },
            enabled = false, // Disable typing, handle click on modifier
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                disabledContainerColor = Color.White, disabledBorderColor = Color.LightGray.copy(alpha = 0.5f),
                disabledTextColor = Color.Black
            )
        )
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
        
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = selectedOption.ifEmpty { "Select..." },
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
        modifier = Modifier.clickable { launcher.launch("image/*") }
    ) {
        // The Main Profile Image
        val painter = if (initialImageUri != null) {
            rememberAsyncImagePainter(initialImageUri)
        } else {
            painterResource(id = R.drawable.profileofplayer)
        }

        Image(
            painter = painter,
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .border(2.dp, Color(0xFF007AFF).copy(alpha = 0.5f), CircleShape)
                .background(Color.LightGray)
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
                contentDescription = "Edit Photo",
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
