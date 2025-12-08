# Forget Password Flow - Implementation Guide

## Overview
A complete password reset flow has been implemented for the MoveUp app, consisting of 4 screens:

1. **ForgetPasswordScreen** - Email input
2. **VerifyCodeScreen** - OTP verification  
3. **NewPasswordScreen** - Set new password
4. **PasswordResetSuccessScreen** - Success confirmation

## Files Created/Modified

### New Files
- `app/src/main/java/com/example/moveup/presentation/auth/ForgetPasswordScreen.kt`
  - Contains all 4 screen composables
  - Fully styled with your app's design system
  - Ready to integrate with your backend API

### Modified Files
1. **Screen.kt** - Added navigation routes:
   - `Screen.ForgetPassword`
   - `Screen.VerifyResetCode` (with email parameter)
   - `Screen.NewPassword`
   - `Screen.PasswordResetSuccess`

2. **NavGraph.kt** - Added navigation composables for all 4 screens

3. **LoginScreen.kt** - Added:
   - "Forgot Password?" link below phone number field
   - Navigation callback parameter

4. **build.gradle.kts** - Added calendar dialog dependencies:
   - `sheets-compose-dialogs:core:1.3.0`
   - `sheets-compose-dialogs:calendar:1.3.0`

## Navigation Flow

```
LoginScreen
    ↓ (Click "Forgot Password?")
ForgetPasswordScreen
    ↓ (Enter email → Click "Reset Password")
VerifyCodeScreen
    ↓ (Enter 5-digit code → Click "Verify Code")
NewPasswordScreen
    ↓ (Enter new password → Click "Update Password")
PasswordResetSuccessScreen
    ↓ (Click "Continue to Login")
LoginScreen
```

## How to Test

### 1. Run the App
```bash
./gradlew clean build
```

### 2. Navigate to Forget Password
- Start app → Navigate to Login screen
- Click "Forgot Password?" link below phone number field

### 3. Test Each Screen

**ForgetPasswordScreen:**
- Enter any email address
- Click "Reset Password"
- Will navigate to VerifyCodeScreen

**VerifyCodeScreen:**
- Enter 5-digit OTP code (use any 5 digits for testing)
- Shows the email you entered
- Click "Verify Code" when all 5 digits entered
- "Resend email" link is clickable

**NewPasswordScreen:**
- Enter new password
- Confirm password (must match)
- Button enables when both fields match
- Click "Update Password"

**PasswordResetSuccessScreen:**
- Shows success message
- Click "Continue to Login" to return to LoginScreen

## Backend Integration Points

You'll need to connect these screens to your backend API:

### 1. ForgetPasswordScreen
```kotlin
onResetPasswordClick = { email ->
    // TODO: Call your API to send reset code email
    // Example: viewModel.sendResetCode(email)
    // On success, navigate to verify screen
    navController.navigate(Screen.VerifyResetCode.createRoute(email))
}
```

### 2. VerifyCodeScreen
```kotlin
onVerifyClick = { code ->
    // TODO: Call your API to verify the reset code
    // Example: viewModel.verifyResetCode(email, code)
    // On success, navigate to new password screen
    navController.navigate(Screen.NewPassword.route)
}

onResendClick = {
    // TODO: Call your API to resend the code
    // Example: viewModel.resendResetCode(email)
}
```

### 3. NewPasswordScreen
```kotlin
onUpdatePasswordClick = { password, confirmPassword ->
    // TODO: Call your API to update the password
    // Example: viewModel.updatePassword(resetToken, password)
    // On success, navigate to success screen
    navController.navigate(Screen.PasswordResetSuccess.route) {
        popUpTo(Screen.ForgetPassword.route) { inclusive = true }
    }
}
```

## Color Scheme

All screens use your app's existing color palette:
- **Primary Blue**: `#007AFF` - Buttons, links, focused states
- **Background**: `#F9F9F9` - Screen background
- **Text Black**: `#1A1A1A` - Primary text
- **Text Grey**: `#8A8A8A` - Secondary text
- **Input Border**: `#E8E8E8` - TextField borders
- **Success Green**: `#4CD964` - Success icon

## Features

✅ **Email Input** - Validates email format
✅ **5-Digit OTP** - Custom styled input boxes with auto-focus
✅ **Password Fields** - Hidden input with validation
✅ **Email Display** - Shows masked email in verification screen
✅ **Resend Code** - Clickable link to resend OTP
✅ **Password Match** - Validates password confirmation
✅ **Success Animation** - Green checkmark with border
✅ **Proper Navigation** - Back stack management
✅ **Responsive UI** - Adapts to different screen sizes

## Additional Calendar Integration

The calendar picker has also been integrated in `AddNewMatchScreen`:
- Click the "Select Date" field in Step 2
- Calendar dialog opens with your app's BrandBlue theme
- Select a date from the calendar
- Date displays in "MMM dd, yyyy" format

## Next Steps

1. **Create ViewModel** (Optional but recommended):
   ```kotlin
   // ForgetPasswordViewModel.kt
   class ForgetPasswordViewModel @Inject constructor(
       private val authRepository: AuthRepository
   ) : ViewModel() {
       
       fun sendResetCode(email: String) {
           // API call
       }
       
       fun verifyResetCode(email: String, code: String) {
           // API call
       }
       
       fun updatePassword(token: String, password: String) {
           // API call
       }
   }
   ```

2. **Add Loading States** - Show progress indicators during API calls

3. **Add Error Handling** - Display error messages for failed requests

4. **Add Analytics** - Track user actions through the flow

5. **Add Rate Limiting** - Prevent spam on resend code

## Preview Support

All screens have preview functions:
- `ForgetPasswordPreview()`
- `VerifyCodePreview()`
- `NewPasswordPreview()`
- `PasswordResetSuccessPreview()`

You can view them in Android Studio's preview pane!

---

**Created:** December 8, 2025
**Status:** ✅ Ready for Backend Integration
