package com.moveup.semicolonltd.presentation.auth

import androidx.compose.foundation.background
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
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
import androidx.compose.foundation.layout.systemBarsPadding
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
import org.jetbrains.compose.resources.stringResource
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
                contentDescription = stringResource(Res.string.action_back),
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
    isPassword: Boolean = false,
    error: String? = null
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
                focusedBorderColor = if (error != null) Color.Red else BluePrimary,
                unfocusedBorderColor = if (error != null) Color.Red else InputBorder,
                cursorColor = BluePrimary
            ),
            isError = error != null
        )
        if (error != null) {
            Text(
                text = error,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
    }
}

// --- Screen 1: Forget Password ---
@Composable
fun ForgetPasswordScreen(
    onBackClick: () -> Unit = {},
    onResetPasswordClick: (String) -> Unit = {},
    viewModel: ForgetPasswordViewModel = org.koin.compose.viewmodel.koinViewModel()
) {
    val state by viewModel.state
    val context = androidx.compose.ui.platform.LocalContext.current

    androidx.compose.runtime.LaunchedEffect(key1 = state.successMessage) {
        state.successMessage?.let { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
            onResetPasswordClick(state.email)
            viewModel.onEvent(ForgetPasswordEvent.SuccessDismissed)
        }
    }

    androidx.compose.runtime.LaunchedEffect(key1 = state.error) {
        state.error?.let { error ->
            android.widget.Toast.makeText(context, error, android.widget.Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        modifier = Modifier.background(BgColor).systemBarsPadding(),
        containerColor = BgColor,
        topBar = { CustomTopBar(onBack = onBackClick) }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 24.dp)
                    .fillMaxSize()
            ) {
                Text(
                    text = stringResource(Res.string.title_forget_password),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.desc_forget_password),
                    fontSize = 16.sp,
                    color = TextGrey
                )
                Spacer(modifier = Modifier.height(32.dp))

                CustomLabeledTextField(
                    label = stringResource(Res.string.label_email),
                    value = state.email,
                    onValueChange = { viewModel.onEvent(ForgetPasswordEvent.EnteredEmail(it)) },
                    placeholder = stringResource(Res.string.hint_enter_email_address),
                    error = state.error
                )

                Spacer(modifier = Modifier.weight(1f))

                PrimaryButton(
                    text = stringResource(Res.string.action_reset_password),
                    enabled = state.email.isNotEmpty() && !state.isLoading,
                    onClick = { viewModel.onEvent(ForgetPasswordEvent.Submit) }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            if (state.isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = BluePrimary
                )
            }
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
    val otpLength = 4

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
                text = stringResource(Res.string.title_check_mail),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            // Styled Text with Email Highlight
            val msgSentResetLink = stringResource(Res.string.msg_sent_reset_link)
            val descEnterDigitCode = stringResource(Res.string.desc_enter_digit_code)
            val annotatedString = buildAnnotatedString {
                append(msgSentResetLink)
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = TextBlack)) {
                    append(email.ifEmpty { "Duha...@gmail.com" })
                }
                append(descEnterDigitCode)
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
                text = stringResource(Res.string.action_verify_code),
                enabled = otpCode.length == otpLength,
                onClick = { onVerifyClick(otpCode) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Resend Email Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = stringResource(Res.string.msg_havent_got_email), color = TextGrey, fontSize = 14.sp)
                Text(
                    text = stringResource(Res.string.action_resend_email),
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
    onUpdatePasswordClick: () -> Unit = {}, // Kept for compatibility if needed, but logic moved to VM
    onNavigateToSuccess: () -> Unit = {},
    viewModel: NewPasswordViewModel = org.koin.compose.viewmodel.koinViewModel()
) {
    val state by viewModel.state
    val context = androidx.compose.ui.platform.LocalContext.current

    androidx.compose.runtime.LaunchedEffect(key1 = state.successMessage) {
        state.successMessage?.let { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.onEvent(NewPasswordEvent.SuccessDismissed)
            onNavigateToSuccess()
        }
    }

    androidx.compose.runtime.LaunchedEffect(key1 = state.error) {
        state.error?.let { error ->
            android.widget.Toast.makeText(context, error, android.widget.Toast.LENGTH_LONG).show()
            viewModel.onEvent(NewPasswordEvent.ErrorDismissed)
        }
    }

    Scaffold(
        containerColor = BgColor,
        topBar = { CustomTopBar(onBack = onBackClick) }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(horizontal = 24.dp)
                    .fillMaxSize()
            ) {
                Text(
                    text = stringResource(Res.string.title_set_new_password),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(Res.string.desc_create_new_password),
                    fontSize = 16.sp,
                    color = TextGrey
                )
                Spacer(modifier = Modifier.height(32.dp))

                CustomLabeledTextField(
                    label = stringResource(Res.string.label_password),
                    value = state.password,
                    onValueChange = { viewModel.onEvent(NewPasswordEvent.EnteredPassword(it)) },
                    placeholder = stringResource(Res.string.hint_new_password),
                    isPassword = true,
                    error = state.passwordError
                )
                Spacer(modifier = Modifier.height(16.dp))
                CustomLabeledTextField(
                    label = stringResource(Res.string.label_confirm_password),
                    value = state.confirmPassword,
                    onValueChange = { viewModel.onEvent(NewPasswordEvent.EnteredConfirmPassword(it)) },
                    placeholder = stringResource(Res.string.hint_reenter_password),
                    isPassword = true
                )

                Spacer(modifier = Modifier.height(32.dp))

                PrimaryButton(
                    text = stringResource(Res.string.action_update_password),
                    enabled = state.password.isNotEmpty() && state.confirmPassword.isNotEmpty() && !state.isLoading,
                    onClick = { viewModel.onEvent(NewPasswordEvent.Submit) }
                )
            }
             if (state.isLoading) {
                androidx.compose.material3.CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = BluePrimary
                )
            }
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
                    contentDescription = stringResource(Res.string.desc_success),
                    tint = SuccessGreen,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = stringResource(Res.string.title_success),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(Res.string.msg_password_changed_success),
                fontSize = 16.sp,
                color = TextGrey,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = stringResource(Res.string.action_continue_to_login),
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


