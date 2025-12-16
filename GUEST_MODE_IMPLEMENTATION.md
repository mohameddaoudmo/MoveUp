# Guest Mode Implementation Guide

## Overview
A complete Guest Mode has been implemented for the MoveUp app, allowing users to explore the application without creating an account, with restricted access to certain features that require authentication.

## ✅ Features Implemented

### 1. Guest Role Selection Dialog
- **Location**: `LoginScreen.kt`
- When users click "Explore as Guest", a dialog appears asking them to choose their role:
  - **Player** - Explore as a player
  - **Playground** (Manager) - Explore as a playground manager
- The selected role determines which home screen they'll see

### 2. Guest Mode in PlayerHomeScreen
- **File**: `PlayerHomeScreen.kt`
- **Changes**:
  - Shows "Hello, Guest!" instead of "Hello, Mohamed!"
  - Guest icon displayed (currently using same profile image, can be changed to a default guest icon)
  - **Restricted Features**:
    - Clicking on **Profile** → Shows `LoginDialog`
    - Clicking on **Add Match** (+) button → Shows `LoginDialog`
    - Bottom navigation **Profile** tab → Shows `LoginDialog`

### 3. Guest Mode in MatchDetailsScreen
- **File**: `MatchDetailsScreen.kt`
- **Restricted Features**:
  - Clicking **"Join Match!"** button → Shows `LoginDialog` asking guest to login or sign up

### 4. LoginDialog Component
- **File**: `presentation/common/LoginDialog.kt`
- **Features**:
  - Beautiful dialog with Lottie animation (football player)
  - **Login** button (filled, blue)
  - **Sign up** button (outlined, blue border)
  - Can be dismissed by clicking outside
- **Design**: Matches the provided design with BrandBlue (#007AFF) color scheme

### 5. Navigation Integration
- **File**: `Screen.kt`
  - Added `isGuest` parameter to `PlayerHome`, `Home`, and `MatchDetails` routes
  - Routes now support query parameters: `?isGuest=true`

- **File**: `NavGraph.kt`
  - Updated `LoginScreen` navigation to handle guest role selection
  - `PlayerHome` extracts `isGuest` from route arguments
  - `MatchDetails` extracts `isGuest` from route arguments
  - Added navigation callbacks for login/signup from guest dialogs

## 🔄 User Flow

### Guest Entry Flow
```
LoginScreen
    ↓ Click "Explore as Guest"
Guest Role Selection Dialog
    ↓ Choose "Player" or "Playground"
PlayerHomeScreen (isGuest=true) or HomeScreen (isGuest=true)
```

### Guest Trying to Access Protected Features
```
PlayerHomeScreen (Guest)
    ↓ Click Profile / Add Match / Profile Tab
LoginDialog
    ↓ Click "Login"
LoginScreen
```

or

```
MatchDetailsScreen (Guest)
    ↓ Click "Join Match!"
LoginDialog
    ↓ Click "Sign up"
SignUpScreen
```

## 📁 Files Modified

### New Files Created:
1. **`presentation/common/LoginDialog.kt`**
   - Reusable login dialog component
   - Used throughout the app for guest restrictions

### Modified Files:
1. **`Screen.kt`**
   - Added `isGuest` parameter to routes

2. **`NavGraph.kt`**
   - Updated guest navigation logic
   - Added `isGuest` parameter extraction
   - Added login/signup navigation callbacks

3. **`LoginScreen.kt`**
   - Added guest role selection dialog
   - Changed `onNavigateAsGuest` signature to accept role parameter
   - Updated preview function

4. **`PlayerHomeScreen.kt`**
   - Added `isGuest` parameter
   - Added `onNavigateToLogin` and `onNavigateToSignUp` callbacks
   - Updated greeting text to show "Hello, Guest!"
   - Added `LoginDialog` integration
   - Restricted access to profile and add match features

5. **`MatchDetailsScreen.kt`**
   - Added `isGuest` parameter
   - Added `onNavigateToLogin` and `onNavigateToSignUp` callbacks
   - Added `LoginDialog` integration
   - Restricted access to "Join Match" feature

## 🎨 Design Consistency

All components use the BrandBlue color scheme:
- **BrandBlue**: `#007AFF`
- **Text Black**: `#1F2937`
- **Text Grey/Gray**: Various shades for descriptions

## 🚀 Testing the Guest Mode

### 1. Start as Guest
```
1. Run the app
2. Navigate to LoginScreen
3. Click "Explore as Guest"
4. Select "Player" or "Playground"
5. You'll land on the respective home screen as a guest
```

### 2. Test Profile Restriction
```
1. On PlayerHomeScreen (as guest)
2. Click on the profile picture or the profile tab
3. LoginDialog should appear
```

### 3. Test Add Match Restriction
```
1. On PlayerHomeScreen (as guest)
2. Click the "+" (Add) button in the header
3. LoginDialog should appear
```

### 4. Test Join Match Restriction
```
1. On PlayerHomeScreen (as guest)
2. Click on a match card to view details
3. Click "Join Match!" button
4. LoginDialog should appear
```

## 📝 Navigation State Management

### Guest State is Preserved Through:
- **Query Parameters**: `isGuest` is passed through route parameters
- **Navigation**: When guest navigates to `MatchDetails`, the `isGuest` state is maintained
- **Back Stack**: Guest state is properly managed when navigating back

### Example Navigation:
```kotlin
// From LoginScreen (Guest selection)
navController.navigate(Screen.PlayerHome.createRoute(isGuest = true))

// From PlayerHome to MatchDetails (Guest state preserved)
navController.navigate(Screen.MatchDetails.createRoute(gameId, isGuest = true))
```

## 🔧 Customization Options

### Change Guest Profile Icon
In `PlayerHomeScreen.kt`, line ~140:
```kotlin
val profileImage = if (isGuest) 
    R.drawable.guest_profile_icon // Change this to your guest icon
else 
    R.drawable.profileofplayer
```

### Add More Guest Restrictions
To restrict more features for guests:

1. **Check if user is guest**:
```kotlin
if (isGuest) {
    showLoginDialog = true
} else {
    // Perform actual action
}
```

2. **Pass isGuest to child composables** if needed

### Customize LoginDialog Animation
In `LoginDialog.kt`, change the Lottie animation:
```kotlin
val composition by rememberLottieComposition(
    LottieCompositionSpec.RawRes(R.raw.your_animation)
)
```

## ⚠️ Important Notes

1. **Lottie Animation**: Ensure `R.raw.footballplayer` exists. If not, update the resource name in `LoginDialog.kt`

2. **Guest Permissions**: Currently, guests can:
   - ✅ View match list
   - ✅ View match details
   - ✅ Browse playgrounds
   - ✅ Filter matches
   - ❌ Join matches (shows login dialog)
   - ❌ Add new matches (shows login dialog)
   - ❌ Access profile (shows login dialog)

3. **Persistence**: Guest mode is session-based. If the app is closed, the user returns to LoginScreen. To persist guest state, you'd need to save it in DataStore/SharedPreferences.

## 🔮 Future Enhancements

1. **Persist Guest State**: Save guest mode preference in DataStore
2. **Guest Conversion**: Track anonymous guest actions and suggest account creation
3. **Limited Guest Features**: Allow limited functionality (e.g., view only 3 matches)
4. **Guest Analytics**: Track guest user behavior
5. **Social Guest Mode**: Allow guests to share match details via deep links

## 📱 Backend Integration Points

When implementing the backend:

1. **No Authentication Required** for guest users
2. **Read-Only API Calls** for:
   - Fetching match list
   - Fetching match details
   - Fetching playground list
   
3. **Require Authentication** for:
   - Joining matches
   - Creating matches
   - Viewing/editing profile
   - Payment operations

Example API pattern:
```kotlin
// In your ViewModel
fun fetchMatches() {
    if (isGuest) {
        // Call public API endpoint
        repository.getPublicMatches()
    } else {
        // Call authenticated endpoint with personalized data
        repository.getUserMatches(userId)
    }
}
```

---

**Created:** December 9, 2025  
**Status:** ✅ Fully Implemented and Ready to Test

