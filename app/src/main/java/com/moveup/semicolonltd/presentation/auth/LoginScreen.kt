package com.moveup.semicolonltd.presentation.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.systemuicontroller.rememberSystemUiController

import androidx.hilt.navigation.compose.hiltViewModel
import com.moveup.semicolonltd.core.util.Resource
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.moveup.semicolonltd.domain.validation.emailValidator
import com.moveup.semicolonltd.domain.validation.passwordValidator

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.res.stringResource
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.moveup.semicolonltd.R

@Composable
fun LoginScreen(
    onBackClick: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    onNavigateAsGuest: (String) -> Unit,
    onSignIn: (String?) -> Unit, // Changed to accept role
    onNavigateToVerifyOtp: (String) -> Unit,
    onNavigateToForgotPassword: () -> Unit = {},
    onNavigateToPendingVerification: () -> Unit = {},
    viewModel: LoginViewModel = hiltViewModel()
) {
    // 1. State Variables for Inputs
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    // Validation State
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    
    // Observe selected role
    val selectedRole by viewModel.selectedRole.collectAsState()
    
    val loginState by viewModel.loginState.collectAsState()
    val showRoleMismatchDialog by viewModel.showRoleMismatchDialog.collectAsState()
    val actualRoleName by viewModel.actualRole.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(loginState) {
        when(val state = loginState) {
            is Resource.Success -> {
                // Determine message to show
                val message = state.data?.message ?: context.getString(R.string.msg_login_successful)
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                
                // Extract user and role from API response
                val userDto = state.data?.data?.user
                val apiRole = userDto?.let { u ->
                    u.role?.name?.uppercase() ?: when (u.roleId) { 1 -> "PLAYGROUNDMASTER"; else -> "PLAYER" }
                } ?: "PLAYER"
                
                // --- ROLE VALIDATION LOGIC ---
                val normalizedSelectedRole = selectedRole?.uppercase() ?: "PLAYER"
                val normalizedApiRole = if (apiRole == "PLAYGROUNDMASTER") "MANAGER" else apiRole
                
                val isRoleMismatch = normalizedSelectedRole != normalizedApiRole
                // -----------------------------

                // If user status is false, navigate to OTP verification
                if (userDto?.status == false) {
                    viewModel.resetLoginState()
                    onNavigateToVerifyOtp(email)
                } else if (isRoleMismatch) {
                    // Trigger role mismatch dialog
                    viewModel.triggerRoleMismatch(apiRole)
                    viewModel.resetLoginState()
                } else {
                    // Save role and navigate to Home
                    viewModel.saveRole(apiRole)
                    viewModel.resetLoginState()
                    onSignIn(apiRole)
                }
            }
            is Resource.Error -> {
                val errorData = state.data
                val message = state.message ?: context.getString(R.string.msg_login_failed)
                
                // Check if status is 406 (account not active), navigate to OTP verification
                if (errorData?.status == 406) {
                    viewModel.resetLoginState()
                    onNavigateToVerifyOtp(email)
                } else if (errorData?.status == 405 && errorData.message.contains("Playground is not active", ignoreCase = true)) {
                    viewModel.resetLoginState()
                    onNavigateToPendingVerification()
                } else {
                    snackbarHostState.showSnackbar(message)
                    viewModel.resetLoginState()
                }
            }
            else -> {}
        }
    }

    // 2. Logic: Button is enabled only if both fields have text
    val isFormValid = email.isNotEmpty() && password.isNotEmpty()

    // Colors
    val backgroundColor = Color(0xFFF9F9F9) // Light Grey Background
    val primaryBlue = Color(0xFF007AFF)     // The Blue used in button/links
    val disabledGrey = Color(0xFF8E8E93)    // The Grey used for disabled button

    // Force status bar to be transparent with dark icons
    val systemUiController = rememberSystemUiController()
    val useDarkIcons = true

    SideEffect {
        systemUiController.setSystemBarsColor(
            color = Color.Transparent,
            darkIcons = useDarkIcons
        )
    }

    Scaffold(
        containerColor = backgroundColor,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.systemBarsPadding()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- Back Button ---
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = Color.Black
                    )
                }
            }
            
            // --- Header Section ---
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = stringResource(R.string.title_explore_app),
                style = MaterialTheme.typography.displaySmall,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                lineHeight = 40.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.desc_explore_app),
                style = MaterialTheme.typography.bodyLarge,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                color = Color.Gray,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            // --- Input Fields ---
            
            // Email Input
            CustomInputField(
                label = stringResource(R.string.label_email),
                placeholder = stringResource(R.string.hint_email),
                value = email,
                onValueChange = { 
                    email = it
                    emailError = null
                },
                keyboardType = KeyboardType.Email,
                isError = emailError != null,
                errorMessage = emailError
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Password Input
            var passwordVisible by remember { mutableStateOf(false) }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.label_password),
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { 
                        password = it
                        passwordError = null
                    },
                    placeholder = { 
                        Text(
                            text = stringResource(R.string.hint_password), 
                            color = Color.Gray.copy(alpha = 0.6f)
                        ) 
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    visualTransformation = if (passwordVisible) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    isError = passwordError != null,
                    trailingIcon = {
                        val image = if (passwordVisible)
                            Icons.Filled.Visibility
                        else Icons.Filled.VisibilityOff

                        // Please make sure you have these icons imported or use vector resources
                        // If not available, we can skip the icon or use standard logic
                        IconButton(onClick = { passwordVisible = !passwordVisible }){
                           Icon(imageVector  = image, contentDescription = null)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFF007AFF),
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                        cursorColor = Color.Black,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            }
            if (passwordError != null) {
                Text(
                    text = passwordError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- Forgot Password Link ---
            Text(
                text = stringResource(R.string.action_forgot_password),
                style = MaterialTheme.typography.bodyMedium,
                color = primaryBlue,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { onNavigateToForgotPassword() }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- Sign In Button ---
            Button(
                onClick = { 
                    // Validate
                    val isEmailValid = emailValidator(email)
                    val isPasswordValid = passwordValidator(password)

                    val invalidEmailMsg = context.getString(R.string.msg_invalid_email)
                    val invalidPasswordMsg = context.getString(R.string.msg_invalid_password)
                    if (!isEmailValid) emailError = invalidEmailMsg
                    if (!isPasswordValid) passwordError = invalidPasswordMsg

                    if (isEmailValid && isPasswordValid) {
                        viewModel.login(email, password)
                    }
                }, // Call API login
                enabled = loginState !is Resource.Loading, // Disable while loading
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    disabledContainerColor = disabledGrey,
                    contentColor = Color.White,
                    disabledContentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                if (loginState is Resource.Loading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = stringResource(R.string.action_sign_in),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Sign Up Link ---
            val msgNoAccount = stringResource(R.string.msg_no_account)
            val actionSignUp = stringResource(R.string.action_sign_up)
            val signUpText = buildAnnotatedString {
                withStyle(style = SpanStyle(color = Color.Gray)) {
                    append(msgNoAccount +" ")
                }
                withStyle(style = SpanStyle(color = primaryBlue, fontWeight = FontWeight.Bold)) {
                    append(actionSignUp)
                }
            }

            Text(
                text = signUpText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onNavigateToSignUp() }
            )

            // --- Bottom Footer (Push to bottom) ---
            Spacer(modifier = Modifier.weight(1f))

            if (selectedRole != "MANAGER") {
                val msgExploreAs = stringResource(R.string.msg_explore_as) +" "
                val roleGuest = stringResource(R.string.role_guest)
                val guestText = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = primaryBlue)) {
                        append(msgExploreAs)
                    }
                    withStyle(style = SpanStyle(color = primaryBlue, fontWeight = FontWeight.Bold)) {
                        append(roleGuest)
                    }
                }
                
                Text(
                    text = guestText,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { 
                            val roleToUse = selectedRole ?: "PLAYER"
                            viewModel.saveRole(roleToUse)
                            onNavigateAsGuest(roleToUse)
                        }
                        .padding(bottom = 16.dp)
                )
            }
            
            
            // Loading Indicator - Removed as it is now in the button
            /*
            if (loginState is Resource.Loading) {
                Box(modifier = Modifier.fillMaxSize()){
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = primaryBlue
                )}
            }
            */
        }
    }

    // --- ROLE MISMATCH DIALOG ---
    if (showRoleMismatchDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.resetRoleMismatch() },
            title = {
                Text(
                    text = stringResource(R.string.title_role_mismatch),
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            },
            text = {
                val selectedDisplay = if (selectedRole == "MANAGER") 
                    stringResource(R.string.role_playground_master) 
                else 
                    stringResource(R.string.role_player)
                
                val actualDisplay = if (actualRoleName?.uppercase() == "PLAYGROUNDMASTER" || actualRoleName?.uppercase() == "MANAGER") 
                    stringResource(R.string.role_playground_master) 
                else 
                    stringResource(R.string.role_player)
                
                Text(
                    text = stringResource(
                        R.string.msg_role_mismatch_desc,
                        selectedDisplay,
                        actualDisplay
                    ),
                    color = Color.DarkGray
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.resetRoleMismatch() },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                ) {
                    Text(text = stringResource(R.string.action_ok), color = Color.White)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }
}

// --- Reusable Component for the Text Fields ---
@Composable
fun CustomInputField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // The Label
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // The Input Box
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { 
                Text(
                    text = placeholder, 
                    color = Color.Gray.copy(alpha = 0.6f)
                ) 
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp), // Rounded borders
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = ImeAction.Next
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF007AFF),
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                cursorColor = Color.Black,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                errorBorderColor = MaterialTheme.colorScheme.error
            ),
            isError = isError
        )
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(
        onBackClick = {},
        onNavigateToSignUp = {},
        onNavigateAsGuest = { _ -> },
        onSignIn = { _ -> },
        onNavigateToVerifyOtp = { _ -> }
    )
}
