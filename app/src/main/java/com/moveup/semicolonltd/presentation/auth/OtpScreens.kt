package com.moveup.semicolonltd.presentation.auth
import androidx.hilt.navigation.compose.hiltViewModel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.ui.res.stringResource
import com.moveup.semicolonltd.R
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.systemuicontroller.rememberSystemUiController

// --- SCREEN 1: EMAIL INPUT ---
@Composable
fun EmailInputScreen(onNavigateNext: (String) -> Unit, onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    val isValid = email.isNotEmpty() // Add real regex validation if needed

    // Force status bar to be transparent with dark icons
    val systemUiController = rememberSystemUiController()
    val useDarkIcons = true

    SideEffect {
        systemUiController.setSystemBarsColor(
            color = Color.White,
            darkIcons = useDarkIcons
        )
    }

    Scaffold(
        modifier = Modifier.background(Color.White).systemBarsPadding(),
        containerColor = Color(0xFFF9F9F9),
        topBar = { SimpleTopBar(onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
                .fillMaxSize()
        ) {
            Text(stringResource(R.string.title_otp_verification), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                stringResource(R.string.desc_otp_verification),
                color = Color.Gray,
                fontSize = 16.sp
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Label outside
            Text(stringResource(R.string.label_email), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
            
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text(stringResource(R.string.hint_email), color = Color.Gray.copy(0.5f)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF007AFF),
                    unfocusedBorderColor = Color.LightGray.copy(0.5f)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.weight(1f))
            
            // Continue Button
            BlueButton(text = stringResource(R.string.action_continue), enabled = isValid) {
                onNavigateNext(email)
            }
        }
    }
}

// --- SCREEN 2: OTP VERIFICATION CODE ---
@Composable
fun OtpVerificationScreen(
    email: String,
    fromLogin: Boolean = false,
    fromForgetPassword: Boolean = false,
    onNavigateNext: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: OTPViewModel = hiltViewModel()
) {
    val otpValues = remember { mutableStateListOf("", "", "", "") }
    val focusRequesters = remember { List(4) { FocusRequester() } }
    
    val verificationState by viewModel.verificationState.collectAsState()
    val resendOtpState by viewModel.resendOtpState.collectAsState()
    val scope = rememberCoroutineScope()
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }

    // Check if all filled to enable button
    val isFull = otpValues.all { it.isNotEmpty() }

    // Force status bar to be transparent with dark icons
    val systemUiController = rememberSystemUiController()
    val useDarkIcons = true

    SideEffect {
        systemUiController.setSystemBarsColor(
            color = Color.White,
            darkIcons = useDarkIcons
        )
    }

    // Auto-focus first field
    LaunchedEffect(Unit) {
        focusRequesters[0].requestFocus()
        if (fromLogin) {
            viewModel.resendOtp(email)
        }
    }
    
    // Handle Verification State
    LaunchedEffect(verificationState) {
        when (val state = verificationState) {
            is com.moveup.semicolonltd.core.util.Resource.Loading -> {
                isLoading = true
            }
            is com.moveup.semicolonltd.core.util.Resource.Success -> {
                isLoading = false
                val role = state.data?.data?.user?.let { user ->
                    // Try to get role name from nested role object first
                    val roleName = user.role?.name?.uppercase()
                    if (roleName != null) {
                        roleName
                    } else {
                        // Fallback to role_id: 1 = PLAYGROUNDMASTER, 2 = PLAYER (or other)
                        when (user.roleId) {
                            1 -> "PLAYGROUNDMASTER"
                            else -> "PLAYER"
                        }
                    }
                } ?: "PLAYER"
                viewModel.resetVerificationState()
                val otp = otpValues.joinToString("")
                if (fromForgetPassword) {
                    onNavigateNext(otp) // Pass OTP for ResetPassword screen
                } else {
                    onNavigateNext(role)
                }
            }
            is com.moveup.semicolonltd.core.util.Resource.Error -> {
                isLoading = false
                errorMessage = state.message
                viewModel.resetVerificationState()
            }
            null -> {
                isLoading = false
            }
        }
    }
    
    // Handle Resend OTP State
    val msgOtpSentSuccessfully = stringResource(R.string.msg_otp_sent_successfully)
    val msgFailedToResendOtp = stringResource(R.string.msg_failed_to_resend_otp)
    LaunchedEffect(resendOtpState) {
        when (val state = resendOtpState) {
            is com.moveup.semicolonltd.core.util.Resource.Success -> {
                snackbarHostState.showSnackbar(
                    message = state.data ?: msgOtpSentSuccessfully,
                    duration = SnackbarDuration.Short
                )
                viewModel.resetResendState()
            }
            is com.moveup.semicolonltd.core.util.Resource.Error -> {
                snackbarHostState.showSnackbar(
                    message = state.message ?: msgFailedToResendOtp,
                    duration = SnackbarDuration.Short
                )
                viewModel.resetResendState()
            }
            else -> { /* Do nothing for Loading and null */ }
        }
    }
    
    if (errorMessage != null) {
        val titleError = stringResource(R.string.title_error)
        val actionOk = stringResource(R.string.action_ok)
        val msgUnknownError = stringResource(R.string.msg_error_generic_unknown)
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text(titleError) },
            text = { Text(errorMessage ?: msgUnknownError) },
            confirmButton = {
                TextButton(onClick = { errorMessage = null }) {
                    Text(actionOk)
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier.background(Color.White).systemBarsPadding(),
        containerColor = Color(0xFFF9F9F9),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = { SimpleTopBar(onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
                .fillMaxSize()
        ) {
            Text(stringResource(R.string.title_verification_code), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                stringResource(R.string.format_verification_code_sent, email),
                color = Color.Gray,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            // OTP BOXES ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(4) { index ->
                    OtpDigitBox(
                        value = otpValues[index],
                        focusRequester = focusRequesters[index],
                        onValueChange = { newValue ->
                            if (newValue.length <= 1) {
                                otpValues[index] = newValue
                                // Logic to move focus forward
                                if (newValue.isNotEmpty() && index < 3) {
                                    focusRequesters[index + 1].requestFocus()
                                }
                                // If filled last digit, hide keyboard or trigger action
                                if (index == 3 && newValue.isNotEmpty()) {
                                    val otp = otpValues.joinToString("")
                                    viewModel.saveOTP(otp)
                                    // optional: Auto verify
                                }
                            }
                        },
                        onBackspace = {
                            // Logic to move focus backward
                            if (otpValues[index].isEmpty() && index > 0) {
                                focusRequesters[index - 1].requestFocus()
                            }
                        }
                    )
                }
            }
            
            if (isLoading) {
                 Spacer(modifier = Modifier.height(16.dp))
                 CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            Spacer(modifier = Modifier.weight(1f))
            
            // Resend OTP text button
            TextButton(
                onClick = {
                    viewModel.resendOtp(email)
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = stringResource(R.string.msg_resend_otp),
                    color = Color(0xFF007AFF),
                    fontSize = 14.sp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            BlueButton(text = stringResource(R.string.action_confirm), enabled = isFull && !isLoading) {
                val otp = otpValues.joinToString("")
                if (fromForgetPassword) {
                    viewModel.verifyOtpPassword(email, otp)
                } else {
                    viewModel.verifyOtp(email, otp)
                }
            }
        }
    }
}


// --- SCREEN 3: SUCCESS ---
@Composable
fun SuccessScreen(
    onNavigateNext: (String?) -> Unit, 
    viewModel: LoginViewModel = hiltViewModel()
) {
    val selectedRole by viewModel.selectedRole.collectAsState()
    val systemUiController = rememberSystemUiController()
    val useDarkIcons = true

    SideEffect {
        systemUiController.setSystemBarsColor(
            color = Color.Transparent,
            darkIcons = useDarkIcons
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFB)), // Very light gray background
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Success Icon
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(Color(0xFFD1E3F6), CircleShape), // Light blue background
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color(0xFF007AFF), CircleShape), // Blue circle
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = stringResource(R.string.desc_success),
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = stringResource(R.string.title_success),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.msg_account_created_success),
                    color = Color(0xFF6B7280), // Gray color from image
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(48.dp))

                BlueButton(
                    text = stringResource(R.string.action_go_to_login),
                    enabled = true
                ) {
                    onNavigateNext(selectedRole)
                }
            }
        }
    }
}

// --- REUSABLE COMPONENTS ---

@Composable
fun OtpDigitBox(
    value: String,
    focusRequester: FocusRequester,
    onValueChange: (String) -> Unit,
    onBackspace: () -> Unit
) {
    // Colors
    val blueColor = Color(0xFF007AFF)
    val grayColor = Color.LightGray.copy(alpha = 0.5f)
    
    var isFocused by remember { mutableStateOf(false) }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .size(70.dp) // Square size
            .focusRequester(focusRequester)
            .onFocusChanged { isFocused = it.isFocused }
            .onKeyEvent { event ->
                // Detect Backspace to move focus back
                if (event.key == Key.Backspace) {
                    onBackspace()
                    false
                } else {
                    false
                }
            },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .border(
                        width = 1.5.dp,
                        color = if (isFocused || value.isNotEmpty()) blueColor else grayColor,
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (value.isNotEmpty()) {
                    Text(
                        text = value,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }
        },
        // We use cursor color Transparent to hide the blinking cursor inside the box
        cursorBrush = SolidColor(Color.Transparent), 
        textStyle = TextStyle(color = Color.Transparent) // Hide actual text input, we show custom Text
    )
}

@Composable
fun BlueButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF007AFF),
            disabledContainerColor = Color(0xFF007AFF).copy(alpha = 0.5f), // Dimmed blue
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(text = text, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun SimpleTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
                tint = Color.Black
            )
        }
    }
}
