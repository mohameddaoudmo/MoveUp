# Example: SignUpScreen Integration

This file shows exactly how to update your `SignUpScreen.kt` to use the `SignUpViewModel` and save data to DataStore.

## Changes Required

### 1. Add imports at the top
```kotlin
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
```

### 2. Update SignUpScreen Composable

**BEFORE:**
```kotlin
@Composable
fun SignUpScreen(
    onBackClick: () -> Unit,
    onNavigateToNext: (String) -> Unit
) {
    var currentStep by remember { mutableIntStateOf(1) }
    
    // Form Data State
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    // ... etc
```

**AFTER:**
```kotlin
@Composable
fun SignUpScreen(
    onBackClick: () -> Unit,
    onNavigateToNext: (String) -> Unit,
    viewModel: SignUpViewModel = hiltViewModel() // ← ADD THIS
) {
    var currentStep by remember { mutableIntStateOf(1) }
    
    // Collect state from ViewModel
    val firstName by viewModel.firstName.collectAsState()
    val lastName by viewModel.lastName.collectAsState()
    val nickName by viewModel.nickName.collectAsState()
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val skillLevel by viewModel.skillLevel.collectAsState()
    val email by viewModel.email.collectAsState()
    val dob by viewModel.dateOfBirth.collectAsState()
    val position by viewModel.position.collectAsState()
    val location by viewModel.location.collectAsState()
```

### 3. Update the Bottom Bar Button

**BEFORE:**
```kotlin
bottomBar = {
    Button(
        onClick = {
            if (currentStep < totalSteps) {
                currentStep++
            } else {
                onNavigateToNext(email)
            }
        },
```

**AFTER:**
```kotlin
bottomBar = {
    Button(
        onClick = {
            if (currentStep < totalSteps) {
                // Save current step data before moving to next
                when(currentStep) {
                    1 -> viewModel.saveStep1()
                    2 -> viewModel.saveStep2()
                    3 -> viewModel.saveStep3()
                }
                currentStep++
            } else {
                // Save final step and navigate
                viewModel.saveStep3()
                onNavigateToNext(email)
            }
        },
```

### 4. Update Step1Content call

**BEFORE:**
```kotlin
when (step) {
    1 -> Step1Content(
        firstName, { firstName = it },
        lastName, { lastName = it },
        nickName, { nickName = it },
        phoneNumber, { phoneNumber = it }
    )
```

**AFTER:**
```kotlin
when (step) {
    1 -> Step1Content(
        firstName, { viewModel.updateFirstName(it) },
        lastName, { viewModel.updateLastName(it) },
        nickName, { viewModel.updateNickName(it) },
        phoneNumber, { viewModel.updatePhoneNumber(it) }
    )
```

### 5. Update Step2Content call

**BEFORE:**
```kotlin
    2 -> Step2Content(skillLevel, { skillLevel = it })
```

**AFTER:**
```kotlin
    2 -> Step2Content(skillLevel, { viewModel.updateSkillLevel(it) })
```

### 6. Update Step3Content call

**BEFORE:**
```kotlin
    3 -> Step3Content(
        email, { email = it },
        dob, { dob = it },
        position, { position = it },
        location, { location = it }
    )
```

**AFTER:**
```kotlin
    3 -> Step3Content(
        email, { viewModel.updateEmail(it) },
        dob, { viewModel.updateDateOfBirth(it) },
        position, { viewModel.updatePosition(it) },
        location, { viewModel.updateLocation(it) }
    )
```

## Complete Example

Here's how your SignUpScreen function should look after integration:

```kotlin
@Composable
fun SignUpScreen(
    onBackClick: () -> Unit,
    onNavigateToNext: (String) -> Unit,
    viewModel: SignUpViewModel = hiltViewModel()
) {
    var currentStep by remember { mutableIntStateOf(1) }
    val totalSteps = 3

    // Collect all state from ViewModel
    val firstName by viewModel.firstName.collectAsState()
    val lastName by viewModel.lastName.collectAsState()
    val nickName by viewModel.nickName.collectAsState()
    val phoneNumber by viewModel.phoneNumber.collectAsState()
    val skillLevel by viewModel.skillLevel.collectAsState()
    val email by viewModel.email.collectAsState()
    val dob by viewModel.dateOfBirth.collectAsState()
    val position by viewModel.position.collectAsState()
    val location by viewModel.location.collectAsState()

    // Colors
    val primaryBlue = Color(0xFF007AFF)
    val lightBlueIndicator = Color(0xFFD1E3F6)
    val backgroundColor = Color(0xFFF9F9F9)

    val systemUiController = rememberSystemUiController()
    
    SideEffect {
        systemUiController.setSystemBarsColor(
            color = Color.White,
            darkIcons = true
        )
    }

    val isNextEnabled = when(currentStep) {
        1 -> firstName.isNotEmpty() && lastName.isNotEmpty() && phoneNumber.isNotEmpty()
        2 -> true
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
                        // Save before moving to next step
                        when(currentStep) {
                            1 -> viewModel.saveStep1()
                            2 -> viewModel.saveStep2()
                        }
                        currentStep++
                    } else {
                        // Final step - save and navigate
                        viewModel.saveStep3()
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
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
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
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(vertical = 24.dp)
            )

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
                        phoneNumber, { viewModel.updatePhoneNumber(it) }
                    )
                    2 -> Step2Content(
                        skillLevel, { viewModel.updateSkillLevel(it) }
                    )
                    3 -> Step3Content(
                        email, { viewModel.updateEmail(it) },
                        dob, { viewModel.updateDateOfBirth(it) },
                        position, { viewModel.updatePosition(it) },
                        location, { viewModel.updateLocation(it) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
```

## Testing

1. **Build the project** to make sure there are no errors
2. **Run the app**
3. Fill in some data in Step 1
4. **Close the app** (don't just minimize)
5. **Reopen the app** and navigate back to SignUp screen
6. ✅ Your data should still be there!

## What Happens

1. User types firstName → `viewModel.updateFirstName()` called → State updated
2. User clicks "Next" → `viewModel.saveStep1()` called → Data saved to DataStore
3. User closes app → Data persists in DataStore
4. User reopens app → ViewModel `init` loads data → UI shows saved data

## Verification

Add this temporary code to see what's saved:

```kotlin
// Add to SignUpScreen body
LaunchedEffect(Unit) {
    viewModel.firstName.collect { 
        Log.d("SignUp", "Loaded firstName: $it")
    }
}
```

Check Logcat when screen opens to see "Loaded firstName: [your saved value]"
