package com.moveup.semicolonltd.presentation.wallet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.airbnb.lottie.compose.*
import com.moveup.semicolonltd.R

private val WarningOrange = Color(0xFFEAA938)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawScreen(
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onMatchesClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    viewModel: WalletViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var amountText by remember { mutableStateOf("") }

    val balanceState by viewModel.balanceState.collectAsState()
    val withdrawState by viewModel.withdrawState.collectAsState()

    var successMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Derive display balance + currency
    val (displayBalance, displayCurrency) = when (val s = balanceState) {
        is WalletBalanceState.Success -> Pair(s.data.data.balance, s.data.data.currency.uppercase())
        else -> Pair("--", "")
    }

    // Handle withdraw state changes
    LaunchedEffect(withdrawState) {
        when (val state = withdrawState) {
            is WithdrawState.Success -> {
                successMessage = state.data.message ?: context.getString(R.string.payment_success)
                viewModel.resetWithdrawState()
                // Refresh balance after success
                viewModel.loadBalance()
                viewModel.loadTransactions()
                kotlinx.coroutines.delay(1500)
                onBackClick()
            }
            is WithdrawState.Error -> {
                errorMessage = state.message
                viewModel.resetWithdrawState()
            }
            else -> {}
        }
    }

    Scaffold(
        containerColor = Color(0xFFF9F9F9),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Withdraw",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextBlack
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFF9F9F9)
                )
            )
        },
        bottomBar = {
            com.moveup.semicolonltd.presentation.common.HomeBottomNavigation(
                currentRoute = "wallet",
                onHomeClick = onHomeClick,
                onSearchClick = onSearchClick,
                onMatchesClick = onMatchesClick,
                onWalletClick = { onBackClick() },
                onProfileClick = onProfileClick
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Lottie Animation
                WithdrawLottieHeader()

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Balance
                Text(
                    text = "Your Available Balance",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (displayCurrency.isNotEmpty()) "$displayBalance $displayCurrency" else displayBalance,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextGray
                )

                Spacer(modifier = Modifier.height(32.dp))

                // 3. Amount Input
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Amount",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextBlack
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amountText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(8.dp)),
                    placeholder = { Text("Enter amount", color = Color.LightGray) },
                    shape = RoundedCornerShape(8.dp),
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.UnfoldMore,
                            contentDescription = "Select",
                            tint = TextBlack
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppBlue,
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Quick Select Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WithdrawQuickAmountButton("50", Modifier.weight(1f)) { amountText = "50" }
                    WithdrawQuickAmountButton("100", Modifier.weight(1f)) { amountText = "100" }
                    WithdrawQuickAmountButton("150", Modifier.weight(1f)) { amountText = "150" }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 5. Warning card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = WarningOrange)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = "Info",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Attention",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please note that the charge paid by the payment gateway is not refundable.",
                            color = Color.White,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 6. CTA Button
                val isEnabled = amountText.isNotEmpty() &&
                        amountText.toDoubleOrNull() != null &&
                        (amountText.toDoubleOrNull() ?: 0.0) > 0
                val isLoading = withdrawState is WithdrawState.Loading

                val btnText = when {
                    isLoading -> "Processing…"
                    isEnabled -> "Request Withdraw of $amountText ${displayCurrency.ifEmpty { "" }}"
                    else -> "Request Withdraw"
                }

                Button(
                    onClick = {
                        if (isEnabled && !isLoading) {
                            viewModel.withdraw(amountText)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEnabled) AppBlue else Color(0xFFA0AEC0)
                    ),
                    enabled = isEnabled && !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = btnText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Secure and Instant Transfer",
                    color = TextGray,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Success snackbar
            successMessage?.let { msg ->
                LaunchedEffect(msg) {
                    kotlinx.coroutines.delay(3000)
                    successMessage = null
                }
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Snackbar(modifier = Modifier.padding(16.dp), containerColor = StatusGreen) {
                        Text(msg, color = Color.White)
                    }
                }
            }

            // Error snackbar
            errorMessage?.let { msg ->
                LaunchedEffect(msg) {
                    kotlinx.coroutines.delay(3000)
                    errorMessage = null
                }
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Snackbar(modifier = Modifier.padding(16.dp), containerColor = AppRed) {
                        Text(msg, color = Color.White)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Lottie Header
// ─────────────────────────────────────────────
@Composable
fun WithdrawLottieHeader() {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.withdraw)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )
    Box(
        modifier = Modifier
            .height(150.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(140.dp)
        )
    }
}

// ─────────────────────────────────────────────
// Quick Amount Button
// ─────────────────────────────────────────────
@Composable
fun WithdrawQuickAmountButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, AppBlue.copy(alpha = 0.5f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = AppBlue
        )
    ) {
        Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
