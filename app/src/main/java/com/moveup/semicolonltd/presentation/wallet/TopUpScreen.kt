package com.moveup.semicolonltd.presentation.wallet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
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

    // Quick-select amounts shown in the UI (matches the design: 5, 25, 50)
    val quickAmounts = listOf("5", "25", "50")
    var selectedAmount by remember { mutableStateOf<String?>(null) }

    val balanceState by viewModel.balanceState.collectAsState()
    val paymentSheetState by viewModel.paymentSheetState.collectAsState()

    var paymentSuccessMessage by remember { mutableStateOf<String?>(null) }
    var paymentErrorMessage by remember { mutableStateOf<String?>(null) }
    var showResultScreen by remember { mutableStateOf<Boolean>(false) }
    var isResultSuccess by remember { mutableStateOf<Boolean>(true) }
    var resultTitle by remember { mutableStateOf<String>("") }
    var resultSubtitle by remember { mutableStateOf<String>("") }

    // Derive display balance + currency
    val (displayBalance, displayCurrency) = when (val s = balanceState) {
        is WalletBalanceState.Success -> Pair(
            if (s.data.data.balance % 1.0 == 0.0) s.data.data.balance.toInt().toString() else s.data.data.balance.toString(),
            s.data.data.currency.uppercase()
        )
        else -> Pair("--", "")
    }

    // ── Stripe PaymentSheet ──────────────────────────────────────────────
    val paymentSheet = rememberPaymentSheet { paymentResult ->
        when (paymentResult) {
            is PaymentSheetResult.Completed -> {
                isResultSuccess = true
                resultTitle = context.getString(R.string.top_up_confirmed_title)
                resultSubtitle = context.getString(R.string.top_up_confirmed_subtitle)
                showResultScreen = true
                
                viewModel.resetPaymentState()
                viewModel.loadBalance()
                viewModel.loadTransactions()
            }
            is PaymentSheetResult.Canceled -> {
                paymentErrorMessage = context.getString(R.string.payment_canceled)
                viewModel.resetPaymentState()
            }
            is PaymentSheetResult.Failed -> {
                isResultSuccess = false
                resultTitle = context.getString(R.string.payment_error_title)
                resultSubtitle = context.getString(R.string.payment_error_subtitle_generic) + "\\n${paymentResult.error.message ?: ""}"
                showResultScreen = true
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
                        countryCode = when (displayCurrency.uppercase()) {
                            "EGP" -> "EG"
                            "GBP" -> "GB"
                            "EUR" -> "FR"
                            else -> "US"
                        },
                        currencyCode = displayCurrency.ifEmpty { "USD" },
                        billingAddressConfig = PaymentSheet.GooglePayConfiguration.BillingAddressConfig(
                            isRequired = true,
                            format = PaymentSheet.GooglePayConfiguration.BillingAddressConfig.Format.Min
                        )
                    )
                )
                paymentSheet.presentWithPaymentIntent(
                    paymentIntentClientSecret = state.data.data.paymentIntent,
                    configuration = configuration
                )
            }
            is PaymentSheetState.Error -> {
                isResultSuccess = false
                resultTitle = context.getString(R.string.payment_error_title)
                resultSubtitle = state.message
                showResultScreen = true
                viewModel.resetPaymentState()
            }
            else -> {}
        }
    }

    val isLoading = paymentSheetState is PaymentSheetState.Loading
    val isEnabled = selectedAmount != null

    val buttonLabel = when {
        isLoading -> stringResource(R.string.top_up_button_loading)
        isEnabled -> stringResource(R.string.top_up_button_format, selectedAmount!!, displayCurrency.ifEmpty { "" })
        else -> stringResource(R.string.top_up_button_default)
    }

    if (showResultScreen) {
        PaymentResultScreen(
            isSuccess = isResultSuccess,
            title = resultTitle,
            subtitle = resultSubtitle,
            buttonText = if (isResultSuccess) stringResource(R.string.action_back_to_wallet) else stringResource(R.string.action_retry),
            onButtonClick = {
                if (isResultSuccess) {
                    onBackClick() // navigate back to wallet
                } else {
                    showResultScreen = false // retry
                }
            }
        )
        return
    }

    Scaffold(
        containerColor = Color(0xFFF2F2F7),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.top_up_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color(0xFF1C1C1E)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.wallet_back_desc),
                            tint = Color(0xFF1C1C1E)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF2F2F7)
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
                Spacer(modifier = Modifier.height(8.dp))

                // 1. Lottie Animation
                TopUpLottieHeader()

                Spacer(modifier = Modifier.height(8.dp))

                // 2. "Your Available Balance" label
                Text(
                    text = stringResource(R.string.top_up_available_balance),
                    fontSize = 13.sp,
                    color = Color(0xFF8E8E93),
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Balance value in blue
                Text(
                    text = if (displayCurrency.isNotEmpty()) "$displayBalance $displayCurrency"
                           else displayBalance,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF007AFF)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 3. Quick-select amount pills (5, 25, 50)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    quickAmounts.forEach { amount ->
                        val isSelected = selectedAmount == amount
                        OutlinedButton(
                            onClick = { selectedAmount = if (isSelected) null else amount },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) Color(0xFF007AFF) else Color(0xFFDDDDDD)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White,
                                contentColor = if (isSelected) Color(0xFF007AFF) else Color(0xFF3C3C43)
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = amount,
                                fontSize = 15.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Disclaimer text with bold highlights
                val disclaimerText = stringResource(R.string.top_up_disclaimer)
                Text(
                    text = buildDisclaimerAnnotatedString(disclaimerText),
                    fontSize = 13.sp,
                    color = Color(0xFF3C3C43),
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.weight(1f))

                // 5. CTA Button
                Button(
                    onClick = {
                        if (isEnabled && !isLoading) {
                            viewModel.createPaymentSheet(selectedAmount!!)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEnabled) Color(0xFF7A8FA6) else Color(0xFFA0AEC0),
                        disabledContainerColor = Color(0xFFA0AEC0)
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

                Spacer(modifier = Modifier.height(10.dp))

                // 6. "Secure and Instant Transfer"
                Text(
                    text = stringResource(R.string.top_up_secure_transfer),
                    fontSize = 12.sp,
                    color = Color(0xFF8E8E93),
                    modifier = Modifier.padding(bottom = 20.dp)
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
// Builds the disclaimer string with bold segments
// ─────────────────────────────────────────────
@Composable
fun buildDisclaimerAnnotatedString(text: String) = buildAnnotatedString {
    val boldPhrases = listOf("original", "You can always see full history")
    var cursor = 0
    val remaining = text
    // naive inline‐bold for known phrases
    append(text)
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
            .height(160.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        LottieAnimation(
            composition = composition,
            progress = { progress },
            modifier = Modifier.size(180.dp)
        )
    }
}

// ─────────────────────────────────────────────
// Quick Amount Button (kept for backwards compat)
// ─────────────────────────────────────────────
@Composable
fun TopUpQuickAmountButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color(0xFF007AFF)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF007AFF)
        )
    ) {
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
