# DataStore Integration Guide

This document explains how to use the DataStore system to save and retrieve user data across all screens in the MoveUp app.

## Overview

All user inputs are automatically saved to **DataStore** (persistent local storage) using the `UserPreferencesManager` class. Each screen has a corresponding ViewModel that handles saving and loading data.

## Architecture

```
UserPreferencesManager (Data Layer)
         ↓
ViewModels (Presentation Layer)
         ↓
Screens (UI Layer)
```

## Files Created

1. **`UserPreferencesManager.kt`** - Core DataStore manager
2. **`DataStoreModule.kt`** - Hilt dependency injection module
3. **ViewModels:**
   - `SignUpViewModel.kt`
   - `OTPViewModel.kt`
   - `PickSportViewModel.kt`
   - `RoleSelectionViewModel.kt`
   - `OnboardingViewModel.kt`

## How to Use in Each Screen

### 1. SignUpScreen

The SignUpScreen has 3 steps, and each step's data is saved automatically.

**Update the screen to use the ViewModel:**

```kotlin
@Composable
fun SignUpScreen(
    onBackClick: () -> Unit,
    onNavigateToNext: (String) -> Unit,
    viewModel: SignUpViewModel = hiltViewModel() // Add this
) {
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
    
    // ... rest of your code
    
    // In your Next button onClick:
    Button(
        onClick = {
            if (currentStep < totalSteps) {
                // Save current step before moving to next
                when(currentStep) {
                    1 -> viewModel.saveStep1()
                    2 -> viewModel.saveStep2()
                    3 -> viewModel.saveStep3()
                }
                currentStep++
            } else {
                viewModel.saveStep3()
                onNavigateToNext(email)
            }
        },
        // ... rest of button code
    ) {
        Text(text = buttonText)
    }
    
    // Update your Step1Content to use ViewModel:
    Step1Content(
        firstName, { viewModel.updateFirstName(it) },
        lastName, { viewModel.updateLastName(it) },
        nickName, { viewModel.updateNickName(it) },
        phoneNumber, { viewModel.updatePhoneNumber(it) }
    )
}
```

### 2. PickSportScreen

**Update the screen:**

```kotlin
@Composable
fun PickSportScreen(
    onBackClick: () -> Unit,
    onNavigateToNext: (String) -> Unit,
    viewModel: PickSportViewModel = hiltViewModel() // Add this
) {
    val savedSport by viewModel.selectedSport.collectAsState()
    
    // Use saved sport as initial selection
    var selectedSportId by remember { mutableStateOf(savedSport.ifEmpty { "football" }) }

    // Save when user selects a sport
    val onSportSelect: (String) -> Unit = { sportId ->
        selectedSportId = sportId
        viewModel.selectSport(sportId)
    }

    // ... rest of your code using onSportSelect
}
```

### 3. RoleSelectionScreen

**Update the screen:**

```kotlin
@Composable
fun RoleSelectionScreen(
    onNavigateToHome: () -> Unit,
    viewModel: RoleSelectionViewModel = hiltViewModel() // Add this
) {
    val savedRole by viewModel.selectedRole.collectAsState()
    var selectedRole by remember { mutableStateOf(savedRole) }
    
    // Update when user selects role
    PlayerCard(
        isSelected = selectedRole == UserRole.PLAYER,
        onClick = {
            selectedRole = UserRole.PLAYER
            viewModel.selectRole(UserRole.PLAYER)
        }
    )
    
    ManagerCard(
        isSelected = selectedRole == UserRole.MANAGER,
        onClick = {
            selectedRole = UserRole.MANAGER
            viewModel.selectRole(UserRole.MANAGER)
        }
    )
}
```

### 4. OTP Screens

**EmailInputScreen:**

```kotlin
@Composable
fun EmailInputScreen(
    onNavigateNext: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: OTPViewModel = hiltViewModel()
) {
    val savedEmail by viewModel.email.collectAsState()
    var email by remember { mutableStateOf(savedEmail) }
    
    // ... your email input field
    
    BlueButton(text = "Continue", enabled = isValid) {
        viewModel.saveEmail(email)
        onNavigateNext(email)
    }
}
```

**OtpVerificationScreen:**

```kotlin
@Composable
fun OtpVerificationScreen(
    email: String,
    onNavigateNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OTPViewModel = hiltViewModel()
) {
    // ... your OTP input
    
    BlueButton(text = "Confirm", enabled = isFull) {
        val otpCode = otpValues.joinToString("")
        viewModel.saveOTP(otpCode)
        onNavigateNext()
    }
}
```

### 5. OnboardingScreen

**Update the screen:**

```kotlin
@Composable
fun OnboardingScreen(
    onNavigateToHome: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    // ... your onboarding code
    
    // When user completes onboarding:
    TextButton(
        onClick = {
            viewModel.completeOnboarding()
            onNavigateToHome()
        }
    ) {
        Text("Skip")
    }
    
    // Or in the next button on last page:
    if (pagerState.currentPage == pages.size - 1) {
        viewModel.completeOnboarding()
        onNavigateToHome()
    }
}
```

## Retrieving Saved Data

You can access saved data from anywhere in the app:

```kotlin
@Composable
fun SomeScreen(
    preferencesManager: UserPreferencesManager = hiltViewModel<SomeViewModel>().preferencesManager
) {
    val firstName by preferencesManager.firstName.collectAsState(initial = "")
    val email by preferencesManager.email.collectAsState(initial = "")
    val selectedSport by preferencesManager.selectedSport.collectAsState(initial = "")
    
    // Use the data
    Text("Welcome $firstName!")
    Text("Selected Sport: $selectedSport")
}
```

## Clearing Data

### Clear all data:
```kotlin
viewModelScope.launch {
    userPreferencesManager.clearAllData()
}
```

### Clear only signup data:
```kotlin
viewModelScope.launch {
    userPreferencesManager.clearSignUpData()
}
```

## What Data is Saved

| Screen | Data Saved |
|--------|-----------|
| **SignUpScreen** | firstName, lastName, nickName, phoneNumber, skillLevel, email, dateOfBirth, position, location |
| **OTP Screens** | email, otpCode |
| **PickSportScreen** | selectedSport |
| **RoleSelectionScreen** | selectedRole |
| **OnboardingScreen** | completionStatus |

## Benefits

✅ **Persistent Storage** - Data survives app restarts
✅ **Automatic Loading** - Data loads automatically when returning to screens
✅ **Type-Safe** - All data types are properly defined
✅ **Reactive** - Uses Kotlin Flow for automatic UI updates
✅ **Easy to Use** - Simple inject and use pattern with Hilt

## Next Steps

1. Sync the Gradle files to download DataStore library
2. Build the project to ensure no errors
3. Update each screen to use its corresponding ViewModel
4. Test the flow by filling forms, closing app, and reopening

## Example: Complete Flow

1. User fills SignUp form → Data saved to DataStore
2. User enters email → Email saved
3. User enters OTP → OTP saved  
4. User selects sport → Sport saved
5. User selects role → Role saved
6. App closes → All data persists
7. App reopens → All data loads automatically
