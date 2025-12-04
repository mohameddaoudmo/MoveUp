package com.example.moveup.presentation.auth

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*

import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.unit.sp
import com.example.moveup.R
import com.google.accompanist.systemuicontroller.rememberSystemUiController

// --- MAIN SCREEN (THE WIZARD) ---
@Composable
fun SignUpScreen(
    onBackClick: () -> Unit,
    onNavigateToNext: (String) -> Unit
) {

    // 1. Wizard State
    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 3

    // 2. Form Data State (Hoisted here so it survives step changes)
    // Step 1 Data
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var nickName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    
    // Step 2 Data
    var skillLevel by remember { mutableFloatStateOf(1f) }
    
    // Step 3 Data
    var email by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var position by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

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
        1 -> firstName.isNotEmpty() && lastName.isNotEmpty() && phoneNumber.isNotEmpty()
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
                        onNavigateToNext(email)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
                    1 -> Step1Content(firstName, { firstName = it }, lastName, { lastName = it }, nickName, { nickName = it }, phoneNumber, { phoneNumber = it })
                    2 -> Step2Content(skillLevel, { skillLevel = it })
                    3 -> Step3Content(email, { email = it }, dob, { dob = it }, position, { position = it }, location, { location = it })
                }
            }
            
            // Add extra space at bottom for scrolling
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

// --- STEP 1: PERSONAL INFO ---
@Composable
fun Step1Content(
    firstName: String, onFirstChange: (String) -> Unit,
    lastName: String, onLastChange: (String) -> Unit,
    nickName: String, onNickChange: (String) -> Unit,
    phone: String, onPhoneChange: (String) -> Unit
) {
    Column {
        LabeledTextField("First Name", "Your First Name", firstName, onFirstChange)
        Spacer(modifier = Modifier.height(16.dp))
        LabeledTextField("Last Name", "Your Last Name", lastName, onLastChange)
        Spacer(modifier = Modifier.height(16.dp))
        LabeledTextField("Nick Name", "Your Nick Name", nickName, onNickChange)
        Spacer(modifier = Modifier.height(16.dp))
        LabeledTextField("Phone Number", "Enter phone number", phone, onPhoneChange, KeyboardType.Phone)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Step2Content(
    skillLevel: Float,
    onSkillChange: (Float) -> Unit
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

        // ... (Avatar Code remains the same) ...

        Spacer(modifier = Modifier.height(60.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Self-Ranking: ${skillLevel.toInt()}",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.height(16.dp))

            // ... (Text Row remains the same) ...

            Slider(
                value = skillLevel,
                onValueChange = { newValue ->
                    // 2. Check logic: Did we cross a number?
                    if (newValue.toInt() != skillLevel.toInt()) {
                        // 3. Trigger Native Vibration
                        if (Build.VERSION.SDK_INT >= 26) {
                            // 50 milliseconds duration, Default strength
                            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                        } else {
                            // Deprecated method for older phones
                            @Suppress("DEPRECATION")
                            vibrator.vibrate(50)
                        }
                    }
                    onSkillChange(newValue)
                },
                valueRange = 1f..10f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.Transparent,
                    activeTrackColor = Color(0xFF007AFF),
                    inactiveTrackColor = Color(0xFFFFE082)
                ),
                thumb = {
                    Image(
                        painter = painterResource(R.drawable.football),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                }
            )
        }
    }
}

// --- STEP 3: DETAILS ---
@Composable
fun Step3Content(
    email: String, onEmailChange: (String) -> Unit,
    dob: String, onDobChange: (String) -> Unit,
    position: String, onPosChange: (String) -> Unit,
    location: String, onLocChange: (String) -> Unit
) {
    Column {
        LabeledTextField("E-mail Address", "Enter email address", email, onEmailChange, KeyboardType.Email)
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Date Picker Field (Mocked)
        LabeledReadOnlyField("Date of Birth", dob.ifEmpty { "DD-MM-YYYY" }, Icons.Default.CalendarToday) {
            // TODO: Show DatePicker Dialog
            onDobChange("23-08-2025") 
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dropdown: Position
        DropdownField("Preferred Position", listOf("GK - Goalkeeper", "CB - Center Back", "ST - Striker"), position, onPosChange)

        Spacer(modifier = Modifier.height(16.dp))

        // Dropdown: Location
        DropdownField("Location", listOf("Egypt, Cairo", "Egypt, Alexandria", "USA, New York"), location, onLocChange)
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

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    SignUpScreen(onBackClick = {}, onNavigateToNext = {})
}
