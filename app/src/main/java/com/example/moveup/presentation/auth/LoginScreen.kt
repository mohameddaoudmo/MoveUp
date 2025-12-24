package com.example.moveup.presentation.auth

import androidx.compose.foundation.clickable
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
import com.example.moveup.core.util.Resource
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff

@Composable
fun LoginScreen(
    onNavigateToSignUp: () -> Unit,
    onNavigateAsGuest: (String) -> Unit,
    onSignIn: (String?) -> Unit, // Changed to accept role
    onNavigateToForgotPassword: () -> Unit = {},
    viewModel: LoginViewModel = hiltViewModel()
) {
    // 1. State Variables for Inputs
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    // Observe selected role
    val selectedRole by viewModel.selectedRole.collectAsState()
    
    val loginState by viewModel.loginState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(loginState) {
        when(val state = loginState) {
            is Resource.Success -> {
                // Determine message to show
                val message = state.data?.message ?: "Login Successful"
                // Only show snackbar if we also navigate or just show validation success?
                // User requirement: "show in Login any error message in snackBar". 
                // Toast for success is fine, or update to snackbar too? 
                // "save token and show in Login any error message in snackBar" -> specific for error.
                // Keeping Success as Toast for now as user specifically mentioned error message in snackBar.
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                viewModel.resetLoginState()
                onSignIn(selectedRole)
            }
            is Resource.Error -> {
                val message = state.message ?: "Login Failed"
                snackbarHostState.showSnackbar(message)
                viewModel.resetLoginState()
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
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // --- Header Section ---
            Spacer(modifier = Modifier.height(40.dp))
            
            Text(
                text = "Explore the App\nFreely",
                style = MaterialTheme.typography.displaySmall,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                lineHeight = 40.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Start discovering features before\ncreating your account",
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
                label = "E-mail Address",
                placeholder = "Enter email address",
                value = email,
                onValueChange = { email = it },
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Password Input
            var passwordVisible by remember { mutableStateOf(false) }

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Password",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { 
                        Text(
                            text = "Enter Password", 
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

            Spacer(modifier = Modifier.height(8.dp))

            // --- Forgot Password Link ---
            Text(
                text = "Forgot Password?",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.End)
                    //.clickable { onNavigateToForgotPassword() } // Disabled
            )

            Spacer(modifier = Modifier.height(32.dp))

            // --- Sign In Button ---
            Button(
                onClick = { 
                    // viewModel.login(email, password) // Disabled
                }, 
                enabled = false, // Permanently disabled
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
                        text = "Sign In",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Sign Up Link ---
            val signUpText = buildAnnotatedString {
                withStyle(style = SpanStyle(color = Color.Gray)) {
                    append("Don't have an account? ")
                }
                withStyle(style = SpanStyle(color = Color.Gray, fontWeight = FontWeight.Bold)) { // Changed to Gray
                    append("Sign up")
                }
            }

            Text(
                text = signUpText,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier //.clickable { onNavigateToSignUp() } // Disabled
            )

            // --- Bottom Footer (Push to bottom) ---
            Spacer(modifier = Modifier.weight(1f))

            val guestText = buildAnnotatedString {
                withStyle(style = SpanStyle(color = primaryBlue)) {
                    append("Explore as ")
                }
                withStyle(style = SpanStyle(color = primaryBlue, fontWeight = FontWeight.Bold)) {
                    append("Guest")
                }
            }
            
            var showGuestDialog by remember { mutableStateOf(false) }

            Text(
                text = guestText,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier
                    .clickable { 
                        if (!selectedRole.isNullOrEmpty()) {
                            onNavigateAsGuest(selectedRole!!)
                        } else {
                            showGuestDialog = true 
                        }
                    }
                    .padding(bottom = 16.dp)
            )
            
            if (showGuestDialog) {
                AlertDialog(
                    onDismissRequest = { showGuestDialog = false },
                    title = { Text("Choose Guest Role") },
                    text = { Text("How would you like to explore the app?") },
                    confirmButton = {
                        Button(
                            onClick = { 
                                showGuestDialog = false
                                onNavigateAsGuest("PLAYER") 
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                        ) {
                            Text("Player")
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = { 
                                showGuestDialog = false
                                onNavigateAsGuest("MANAGER") 
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryBlue)
                        ) {
                            Text("Playground")
                        }
                    },
                    containerColor = Color.White,
                    titleContentColor = Color.Black,
                    textContentColor = Color.Gray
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
}

// --- Reusable Component for the Text Fields ---
@Composable
fun CustomInputField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType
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
                unfocusedTextColor = Color.Black
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    LoginScreen(
        onNavigateToSignUp = {},
        onNavigateAsGuest = { _ -> },
        onSignIn = { _ -> }
    )
}
