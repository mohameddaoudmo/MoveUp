package com.moveup.semicolonltd.presentation.wallet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.airbnb.lottie.compose.*
import com.moveup.semicolonltd.R
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopUpScreen(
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
    val paymentSheetState by viewModel.paymentSheetState.collectAsState()

    var paymentSuccessMessage by remember { mutableStateOf<String?>(null) }
    var paymentErrorMessage by remember { mutableStateOf<String?>(null) }

    // Derive display balance + currency
    val (displayBalance, displayCurrency) = when (val s = balanceState) {
        is WalletBalanceState.Success -> Pair(s.data.data.balance, s.data.data.currency.uppercase())
        else -> Pair("--", "")
    }

    // ── Stripe PaymentSheet ──────────────────────────────────────────────
    val paymentSheet = rememberPaymentSheet { paymentResult ->
        when (paymentResult) {
            is PaymentSheetResult.Completed -> {
                paymentSuccessMessage = context.getString(R.string.payment_success)
                viewModel.resetPaymentState()
                viewModel.loadBalance()
                viewModel.loadTransactions()
            }
            is PaymentSheetResult.Canceled -> {
                paymentErrorMessage = context.getString(R.string.payment_canceled)
                viewModel.resetPaymentState()
            }
            is PaymentSheetResult.Failed -> {
                paymentErrorMessage = context.getString(
                    R.string.payment_failed,
                    paymentResult.error.message ?: ""
                )
                viewModel.resetPaymentState()
            }
        }
    }

    // When ViewModel signals a ready payment intent → present the Stripe sheet
    LaunchedEffect(paymentSheetState) {
        when (val state = paymentSheetState) {
            is PaymentSheetState.Success -> {
                PaymentConfiguration.init(context, state.data.data.publishableKey)

                val customerConfig = state.data.data.customer?.let { customerId ->
                    state.data.data.ephemeralKey?.let { ephemeralKey ->
                        PaymentSheet.CustomerConfiguration(
                            id = customerId,
                            ephemeralKeySecret = ephemeralKey
                        )
                    }
                }
                val configuration = PaymentSheet.Configuration(
                    merchantDisplayName = "MoveUp",
                    customer = customerConfig,
                    allowsDelayedPaymentMethods = true,
                    googlePay = PaymentSheet.GooglePayConfiguration(
                        environment = PaymentSheet.GooglePayConfiguration.Environment.Test,
                        countryCode = "US",
                        currencyCode = "USD"
                    )
                )
                paymentSheet.presentWithPaymentIntent(
                    paymentIntentClientSecret = state.data.data.paymentIntent,
                    configuration = configuration
                )
            }
            is PaymentSheetState.Error -> {
                paymentErrorMessage = state.message
                viewModel.resetPaymentState()
            }
            else -> {}
        }
    }

    val isLoading = paymentSheetState is PaymentSheetState.Loading

    Scaffold(
        containerColor = Color(0xFFF9F9F9),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Top-Up",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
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
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Lottie Animation
                TopUpLottieHeader()

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Balance
                Text(
                    text = "Your Available Balance",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (displayCurrency.isNotEmpty()) "$displayBalance $displayCurrency"
                           else displayBalance,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(32.dp))

                // 3. Amount label + input
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Amount",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        if (it.all { char -> char.isDigit() || char == '.' }) amountText = it
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(8.dp)),
                    placeholder = { Text("Enter amount", color = Color.LightGray) },
                    shape = RoundedCornerShape(8.dp),
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.UnfoldMore,
                            contentDescription = "Adjust amount",
                            tint = Color.Black
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedBorderColor = AppBlue
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Quick amount buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TopUpQuickAmountButton("50", Modifier.weight(1f)) { amountText = "50" }
                    TopUpQuickAmountButton("100", Modifier.weight(1f)) { amountText = "100" }
                    TopUpQuickAmountButton("150", Modifier.weight(1f)) { amountText = "150" }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 5. Disclaimer
                Text(
                    text = "You can withdraw the amount to your original payment method (fees apply). " +
                            "You can always see full history of your transactions at your profile / Wallet.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.weight(1f))

                // 6. CTA Button
                val isEnabled = amountText.isNotEmpty() &&
                        amountText.toDoubleOrNull() != null &&
                        (amountText.toDoubleOrNull() ?: 0.0) > 0

                val buttonLabel = when {
                    isLoading -> "Loading…"
                    isEnabled -> "Top-Up $amountText ${displayCurrency.ifEmpty { "" }}"
                    else -> "Enter Amount"
                }

                Button(
                    onClick = {
                        if (isEnabled && !isLoading) {
                            viewModel.createPaymentSheet(amountText)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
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
                            text = buttonLabel,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Secure and Instant Transfer",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }

            // ── Snackbars ─────────────────────────────────────────────────
            paymentSuccessMessage?.let { msg ->
                LaunchedEffect(msg) {
                    kotlinx.coroutines.delay(3000)
                    paymentSuccessMessage = null
                }
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Snackbar(
                        modifier = Modifier.padding(16.dp),
                        containerColor = StatusGreen
                    ) { Text(msg, color = Color.White) }
                }
            }

            paymentErrorMessage?.let { msg ->
                LaunchedEffect(msg) {
                    kotlinx.coroutines.delay(3000)
                    paymentErrorMessage = null
                }
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Snackbar(
                        modifier = Modifier.padding(16.dp),
                        containerColor = AppRed
                    ) { Text(msg, color = Color.White) }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Lottie Header
// ─────────────────────────────────────────────
@Composable
fun TopUpLottieHeader() {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.payment)
    )
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )
    Box(
        modifier = Modifier
            .height(180.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(200.dp)
        )
    }
}

// ─────────────────────────────────────────────
// Quick Amount Button
// ─────────────────────────────────────────────
@Composable
fun TopUpQuickAmountButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, AppBlue),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = AppBlue
        )
    ) {
        Text(text = text, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
