import os
import re

def rewrite(filepath, replacements):
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    for old, new in replacements:
        if type(old) == str:
            content = content.replace(old, new)
        else:
            content = old.sub(new, content)
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(content)

base_dir = r'c:\Users\dell\AndroidStudioProjects\MoveUp\app\src\commonMain\kotlin\com\moveup\semicolonltd\presentation'

# LoginScreen.kt
rewrite(os.path.join(base_dir, 'auth', 'LoginScreen.kt'), [
    ('getString(Res.string.msg_login_successful)', '"Login successful"'),
    ('getString(Res.string.msg_unexpected_error)', '"Unexpected error"')
])

# LoginViewModel.kt
rewrite(os.path.join(base_dir, 'auth', 'LoginViewModel.kt'), [
    ('import dagger.hilt.android.qualifiers.ApplicationContext\n', ''),
    ('@ApplicationContext context: Context,', '')
])

# OtpScreens.kt
rewrite(os.path.join(base_dir, 'auth', 'OtpScreens.kt'), [
    ('import com.google.accompanist.systemuicontroller.rememberSystemUiController\n', ''),
    ('val systemUiController = rememberSystemUiController()', ''),
    (re.compile(r'systemUiController\.setSystemBarsColor\([\s\S]*?\)'), '')
])

# PendingVerificationScreen.kt
rewrite(os.path.join(base_dir, 'auth', 'PendingVerificationScreen.kt'), [
    ('import com.google.accompanist.systemuicontroller.rememberSystemUiController\n', ''),
    ('val systemUiController = rememberSystemUiController()', ''),
    (re.compile(r'systemUiController\.setSystemBarsColor\([\s\S]*?\)'), '')
])

# PlaygroundMasterSignUpScreen.kt
rewrite(os.path.join(base_dir, 'auth', 'PlaygroundMasterSignUpScreen.kt'), [
    (re.compile(r'import com\.maxkeppeler[\s\S]*?\n'), ''),
    ('val imageUri by viewModel.imageBytes.collectAsState()', 'val imageBytes by viewModel.imageBytes.collectAsState()'),
    ('val imageUri by viewModel.imageUri.collectAsState()', 'val imageBytes by viewModel.imageBytes.collectAsState()'),
    ('updateImageUri', 'updateImageBytes'),
    ('getString(Res.string.msg_sign_up_successful)', '"Sign up successful"'),
    ('initialImageUri = imageUri', 'initialImageBytes = imageBytes'),
    ('import kotlin.ByteArray\n', '')
])

# SignUpScreen.kt
rewrite(os.path.join(base_dir, 'auth', 'SignUpScreen.kt'), [
    ('val imageUri by viewModel.imageUri.collectAsState()', 'val imageBytes by viewModel.imageBytes.collectAsState()'),
    ('updateImageUri', 'updateImageBytes'),
    ('.crossfade(true)', ''),
    ('vibrator?.vibrate', '// vibrator?.vibrate'),
    ('painterResource(id = Res.drawable.Res.drawable.location)', 'painterResource(Res.drawable.location)'),
    ('painterResource(id = Res.drawable', 'painterResource(Res.drawable')
])

# PlayerProfileEditScreen.kt
rewrite(os.path.join(base_dir, 'profile', 'PlayerProfileEditScreen.kt'), [
    ('Icons.Filled.ArrowBack', 'Icons.AutoMirrored.Filled.ArrowBack'),
    ('currentImageUrl = state.userProfileImage', 'userProfileImage = state.userProfileImage'),
    ('import androidx.compose.material.icons.filled.ArrowBack', 'import androidx.compose.material.icons.automirrored.filled.ArrowBack')
])
