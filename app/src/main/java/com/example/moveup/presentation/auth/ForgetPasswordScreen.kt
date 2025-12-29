package com.example.moveup.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- Constants & Colors ---
val BluePrimary = Color(0xFF007AFF)
val TextBlack = Color(0xFF1A1A1A)
val TextGrey = Color(0xFF8A8A8A)
val BgColor = Color(0xFFF9F9F9)
val InputBorder = Color(0xFFE8E8E8)
val SuccessGreen = Color(0xFF4CD964)

// --- Reusable Components ---

@Composable
fun CustomTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.Black
            )
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = BluePrimary,
            disabledContainerColor = Color.Gray
        )
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun CustomLabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextBlack,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = BluePrimary,
                unfocusedBorderColor = InputBorder,
                cursorColor = BluePrimary
            )
        )
    }
}

// --- Screen 1: Forget Password ---
@Composable
fun ForgetPasswordScreen(
    onBackClick: () -> Unit = {},
    onResetPasswordClick: (String) -> Unit = {}
) {
    var email by remember { mutableStateOf("") }

    Scaffold(
        containerColor = BgColor,
        topBar = { CustomTopBar(onBack = onBackClick) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 24.dp)
                .fillMaxSize()
        ) {
            Text(
                text = "Forget Password",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Please enter your email to reset the password",
                fontSize = 16.sp,
                color = TextGrey
            )
            Spacer(modifier = Modifier.height(32.dp))

            CustomLabeledTextField(
                label = "E-mail Address",
                value = email,
                onValueChange = { email = it },
                placeholder = "Enter your email address"
            )

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = "Reset Password",
                enabled = email.isNotEmpty(),
                onClick = { onResetPasswordClick(email) }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// --- Screen 2: Verify Code (OTP) ---
@Composable
fun VerifyCodeScreen(
    email: String = "",
    onBackClick: () -> Unit = {},
    onVerifyClick: (String) -> Unit = {},
    onResendClick: () -> Unit = {}
) {
    var otpCode by remember { mutableStateOf("") }
    val otpLength = 5

    Scaffold(
        containerColor = BgColor,
        topBar = { CustomTopBar(onBack = onBackClick) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 24.dp)
                .fillMaxSize()
        ) {
            Text(
                text = "Check your Mail",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            // Styled Text with Email Highlight
            val annotatedString = buildAnnotatedString {
                append("We sent a reset link to ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = TextBlack)) {
                    append(email.ifEmpty { "Duha...@gmail.com" })
                }
                append("\nenter 5 digit code that mentioned in the email")
            }
            Text(text = annotatedString, fontSize = 16.sp, color = TextGrey)
            
            Spacer(modifier = Modifier.height(32.dp))

            // OTP Input
            BasicTextField(
                value = otpCode,
                onValueChange = { if (it.length <= otpLength && it.all { char -> char.isDigit() }) otpCode = it },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                decorationBox = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(otpLength) { index ->
                            val char = when {
                                index >= otpCode.length -> ""
                                else -> otpCode[index].toString()
                            }
                            val isFocused = index == otpCode.length
                            val isFilled = char.isNotEmpty()

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(0.85f)
                                    .background(Color.White, RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isFocused || isFilled) 1.5.dp else 1.dp,
                                        color = if (isFocused || isFilled) BluePrimary else InputBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = char,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextBlack
                                )
                            }
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = "Verify Code",
                enabled = otpCode.length == otpLength,
                onClick = { onVerifyClick(otpCode) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Resend Email Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = "Haven't got the email yet? ", color = TextGrey, fontSize = 14.sp)
                Text(
                    text = "Resend email",
                    color = BluePrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onResendClick() }
                )
            }
        }
    }
}

// --- Screen 3: New Password ---
@Composable
fun NewPasswordScreen(
    onBackClick: () -> Unit = {},
    onUpdatePasswordClick: (String, String) -> Unit = { _, _ -> }
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Scaffold(
        containerColor = BgColor,
        topBar = { CustomTopBar(onBack = onBackClick) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 24.dp)
                .fillMaxSize()
        ) {
            Text(
                text = "Set a New Password",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Create a new password. Ensure it differs from previous ones for security",
                fontSize = 16.sp,
                color = TextGrey
            )
            Spacer(modifier = Modifier.height(32.dp))

            CustomLabeledTextField(
                label = "Password",
                value = password,
                onValueChange = { password = it },
                placeholder = "Enter your new password",
                isPassword = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            CustomLabeledTextField(
                label = "Confirm Password",
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                placeholder = "Re-enter password",
                isPassword = true
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = "Update Password",
                enabled = password.isNotEmpty() && password == confirmPassword,
                onClick = { onUpdatePasswordClick(password, confirmPassword) }
            )
        }
    }
}

// --- Screen 4: Success ---
@Composable
fun PasswordResetSuccessScreen(
    onBackClick: () -> Unit = {},
    onContinueClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = BgColor,
        topBar = { CustomTopBar(onBack = onBackClick) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 24.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Success Icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(3.dp, SuccessGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Success",
                    tint = SuccessGreen,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Success!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Congratulations! Your password has been changed. Click continue to login",
                fontSize = 16.sp,
                color = TextGrey,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = "Continue to Login",
                onClick = onContinueClick
            )
        }
    }
}

// Preview to check the layout without running emulator
@Preview(showBackground = true)
@Composable
fun ForgetPasswordPreview() {
    MaterialTheme {
        ForgetPasswordScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun VerifyCodePreview() {
    MaterialTheme {
        VerifyCodeScreen(email = "duhaosama2930@gmail.com")
    }
}

@Preview(showBackground = true)
@Composable
fun NewPasswordPreview() {
    MaterialTheme {
        NewPasswordScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun PasswordResetSuccessPreview() {
    MaterialTheme {
        PasswordResetSuccessScreen()
    }
}
