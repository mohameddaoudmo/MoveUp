package com.moveup.semicolonltd.presentation.wallet

import androidx.compose.foundation.background
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.moveup.semicolonltd.presentation.common.KmpLottieAnimation
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val WarningOrange = Color(0xFFEAA938)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawScreen(
    onBackClick: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onMatchesClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    viewModel: WalletViewModel = koinViewModel()
) {

    var amountText by remember { mutableStateOf("") }

    val balanceState by viewModel.balanceState.collectAsState()
    val withdrawState by viewModel.withdrawState.collectAsState()
    val refundFees by viewModel.refundFees.collectAsState()

    var successMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showResultScreen by remember { mutableStateOf<Boolean>(false) }
    var isResultSuccess by remember { mutableStateOf<Boolean>(true) }
    var resultTitle by remember { mutableStateOf<String>("") }
    var resultSubtitle by remember { mutableStateOf<String>("") }

    // Derive display balance + currency
    val (displayBalance, displayCurrency) = when (val s = balanceState) {
        is WalletBalanceState.Success -> {
            val balance = s.data.data?.balance ?: 0.0
            val currency = s.data.data?.currency?.uppercase().orEmpty()
            Pair(
                if (balance % 1.0 == 0.0) balance.toInt().toString() else balance.toString(),
                currency
            )
        }
        else -> Pair("--", "")
    }

    // Handle withdraw state changes
    LaunchedEffect(withdrawState) {
        when (val state = withdrawState) {
            is WithdrawState.Success -> {
                isResultSuccess = true
                resultTitle = org.jetbrains.compose.resources.getString(Res.string.withdraw_confirmed_title)
                resultSubtitle = state.data.data?.debitSystem ?: state.data.message ?: org.jetbrains.compose.resources.getString(Res.string.withdraw_confirmed_subtitle)
                showResultScreen = true
                viewModel.resetWithdrawState()
                viewModel.loadBalance()
                viewModel.loadTransactions()
            }
            is WithdrawState.Error -> {
                isResultSuccess = false
                resultTitle = org.jetbrains.compose.resources.getString(Res.string.payment_error_title)
                resultSubtitle = state.message
                showResultScreen = true
                viewModel.resetWithdrawState()
            }
            else -> {}
        }
    }

    val msgInsufficientBalance = org.jetbrains.compose.resources.stringResource(com.moveup.semicolonltd.generated.resources.Res.string.msg_insufficient_balance)
    val rawAmount = amountText.toDoubleOrNull() ?: 0.0
    val feePercentage = refundFees.removeSuffix("%").toDoubleOrNull() ?: 2.9
    val totalFee = rawAmount * (feePercentage / 100)
    val netAmount = (rawAmount - totalFee).coerceAtLeast(0.0)
    val displayNetAmount = if (netAmount % 1.0 == 0.0) netAmount.toInt().toString() else netAmount.formatAmount()

    val isEnabled = amountText.isNotEmpty() && rawAmount > 0
    val isLoading = withdrawState is WithdrawState.Loading

    val buttonLabel = when {
        isLoading -> stringResource(Res.string.withdraw_button_loading)
        isEnabled -> stringResource(Res.string.withdraw_button_format, displayNetAmount, displayCurrency.ifEmpty { "" })
        else -> stringResource(Res.string.withdraw_button_default)
    }

    if (showResultScreen) {
        PaymentResultScreen(
            isSuccess = isResultSuccess,
            title = resultTitle,
            subtitle = resultSubtitle,
            buttonText = if (isResultSuccess) stringResource(Res.string.action_back_to_wallet) else stringResource(Res.string.action_retry),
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
                        text = stringResource(Res.string.withdraw_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1C1E)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.wallet_back_desc),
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // 1. Lottie Animation
                WithdrawLottieHeader()

                Spacer(modifier = Modifier.height(8.dp))

                // 2. "Your Available Balance" label in gray
                Text(
                    text = stringResource(Res.string.top_up_available_balance),
                    fontSize = 13.sp,
                    color = Color(0xFF8E8E93),
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Balance value in blue bold
                Text(
                    text = if (displayCurrency.isNotEmpty()) "$displayBalance $displayCurrency"
                           else displayBalance,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF007AFF)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // 3. "Amount" label
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(Res.string.top_up_amount),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1C1C1E)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                // 4. Amount Input Field with up/down spinner
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amountText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(10.dp)),
                    placeholder = {
                        Text(
                            text = stringResource(Res.string.top_up_enter_amount),
                            color = Color(0xFFC7C7CC),
                            fontSize = 15.sp
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    trailingIcon = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = stringResource(Res.string.content_desc_increase_amount),
                                tint = Color(0xFF8E8E93),
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        val currentVal = amountText.toDoubleOrNull() ?: 0.0
                                        val newVal = (currentVal + 1).coerceAtLeast(0.0)
                                        amountText = if (newVal % 1.0 == 0.0) newVal.toInt().toString() else newVal.toString()
                                    }
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = stringResource(Res.string.content_desc_decrease_amount),
                                tint = Color(0xFF8E8E93),
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        val currentVal = amountText.toDoubleOrNull() ?: 0.0
                                        val newVal = (currentVal - 1).coerceAtLeast(0.0)
                                        amountText = if (newVal % 1.0 == 0.0) newVal.toInt().toString() else newVal.toString()
                                    }
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF007AFF),
                        unfocusedBorderColor = Color(0xFFE5E5EA),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 5. Orange Attention Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = WarningOrange)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(Res.string.withdraw_attention),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(Res.string.withdraw_note, refundFees),
                            fontSize = 12.sp,
                            color = Color.White,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // 6. CTA Button — bright blue as in the mockup
                Button(
                    onClick = {
                        if (isEnabled && !isLoading) {
                            val amount = amountText.toDoubleOrNull() ?: 0.0
                            val balance = displayBalance.toDoubleOrNull() ?: 0.0
                            
                            if (amount > balance) {
                                errorMessage = msgInsufficientBalance
                            } else {
                                viewModel.withdraw(amountText)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEnabled) Color(0xFF007AFF) else Color(0xFFA0AEC0),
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

                // 7. "Secure and Instant Transfer"
                Text(
                    text = stringResource(Res.string.top_up_secure_transfer),
                    fontSize = 12.sp,
                    color = Color(0xFF8E8E93),
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }

            // ── Success snackbar ──────────────────────────────────────────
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

            // ── Error snackbar ────────────────────────────────────────────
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
    Box(
        modifier = Modifier
            .height(150.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        com.moveup.semicolonltd.presentation.common.KmpLottieAnimation(
            rawResName = "withdraw",
            modifier = Modifier.size(140.dp)
        )
    }
}

// ─────────────────────────────────────────────
// Quick Amount Button (kept for backwards compat)
// ─────────────────────────────────────────────
@Composable
fun WithdrawQuickAmountButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF007AFF)
        )
    ) {
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}



