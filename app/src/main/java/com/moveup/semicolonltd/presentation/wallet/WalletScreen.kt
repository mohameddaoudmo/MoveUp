package com.moveup.semicolonltd.presentation.wallet

import com.moveup.semicolonltd.presentation.common.HomeBottomNavigation
import com.moveup.semicolonltd.presentation.common.WalletBalanceShimmer
import com.moveup.semicolonltd.presentation.common.TransactionItemShimmer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.stripe.android.PaymentConfiguration
import com.stripe.android.paymentsheet.PaymentSheet
import com.stripe.android.paymentsheet.PaymentSheetResult
import com.stripe.android.paymentsheet.rememberPaymentSheet
import com.moveup.semicolonltd.R

// Colors
val AppBlue = Color(0xFF007AFF)
val AppGreen = Color(0xFF2ECC71)
val AppOrange = Color(0xFFE67E22)
val AppRed = Color(0xFFE74C3C)
val LightGrayBg = Color(0xFFF8F9FA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onMatchesClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    viewModel: WalletViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val paymentSheetState by viewModel.paymentSheetState.collectAsState()
    val transactionsState by viewModel.transactionsState.collectAsState()
    val balanceState by viewModel.balanceState.collectAsState()
    
    var showTopUpDialog by remember { mutableStateOf(false) }
    var paymentSuccessMessage by remember { mutableStateOf<String?>(null) }
    var paymentErrorMessage by remember { mutableStateOf<String?>(null) }
    
    // Stripe PaymentSheet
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
                paymentErrorMessage = context.getString(R.string.payment_failed, paymentResult.error.message ?: "")
                viewModel.resetPaymentState()
            }
        }
    }
    
    // Handle payment sheet state changes
    LaunchedEffect(paymentSheetState) {
        when (val state = paymentSheetState) {
            is PaymentSheetState.Success -> {
                // Initialize PaymentConfiguration with publishable key
                PaymentConfiguration.init(context, state.data.data.publishableKey)
                
                // Present PaymentSheet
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
            }
            else -> {}
        }
    }
    
    val withdrawState by viewModel.withdrawState.collectAsState()
    var showWithdrawDialog by remember { mutableStateOf(false) } // State for withdraw dialog

    // Handle withdraw state
    LaunchedEffect(withdrawState) {
        when (val state = withdrawState) {
            is WithdrawState.Success -> {
                paymentSuccessMessage = state.data.message ?: "Withdrawal successful"
                viewModel.resetWithdrawState()
                // Balance and transactions are reloaded in ViewModel
            }
            is WithdrawState.Error -> {
                paymentErrorMessage = state.message
                viewModel.resetWithdrawState()
            }
            else -> {}
        }
    }

    // Pull to Refresh State
    @OptIn(ExperimentalMaterial3Api::class)
    val pullRefreshState = rememberPullToRefreshState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        containerColor = LightGrayBg,
        topBar = { WalletTopBar() },
        bottomBar = { 
            HomeBottomNavigation(
                currentRoute = "wallet",
                onHomeClick = onHomeClick,
                onSearchClick = onSearchClick,
                onMatchesClick = onMatchesClick,
                onWalletClick = {}, // Already on wallet
                onProfileClick = onProfileClick
            )
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() },
            state = pullRefreshState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                item { 
                    when(val state = balanceState) {
                        is WalletBalanceState.Success -> {
                            BalanceHeader(
                                balance = state.data.data.balance,
                                currency = state.data.data.currency
                            )
                        }
                        is WalletBalanceState.Loading -> {
                             WalletBalanceShimmer()
                        }
                        is WalletBalanceState.Error -> {
                             // Fallback or error view
                             BalanceHeader(balance = "--", currency = "")
                        }
                        else -> BalanceHeader(balance = "--", currency = "")
                    }
                }
                item { 
                    ActionButtons(
                        onTopUpClick = { showTopUpDialog = true },
                        onWithdrawClick = { showWithdrawDialog = true }
                    ) 
                }
//                item { BalanceBreakdownCard() }
                item { Text(stringResource(R.string.wallet_transactions_title), fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                
                // Transaction List
                when (val state = transactionsState) {
                    is TransactionHistoryState.Loading -> {
                        items(5) {
                            TransactionItemShimmer()
                        }
                    }
                    is TransactionHistoryState.Error -> {
                        item {
                            Text(text = state.message, color = AppRed, modifier = Modifier.padding(16.dp))
                        }
                    }
                    is TransactionHistoryState.Success -> {
                        if (state.transactions.isEmpty()) {
                            item {
                                Text(stringResource(R.string.wallet_no_transactions), color = Color.Gray, modifier = Modifier.padding(16.dp))
                            }
                        } else {
                            items(state.transactions.size) { index ->
                                val transaction = state.transactions[index]
                                val isPositive = transaction.type == "deposit"
                                val amountPrefix = if (isPositive) "+" else "-"
                                val amountColor = if (isPositive) AppGreen else AppRed
                                
                                TransactionItem(
                                    isPositive = isPositive,
                                    title = transaction.description.ifEmpty { transaction.type.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() } },
                                    subtitle = transaction.date,
                                    amount = "$amountPrefix${transaction.amount} ${transaction.currency.uppercase()}"
                                )
                                if (index < state.transactions.size - 1) HorizontalDivider(color = Color.LightGray.copy(0.3f))
                            }
                        }
                    }
                    is TransactionHistoryState.Idle -> {
                        // Do nothing or show loading
                    }
                }
            }
            
            // Top Up Dialog
            if (showTopUpDialog) {
                TopUpDialog(
                    onDismiss = { showTopUpDialog = false },
                    onConfirm = { amount ->
                        showTopUpDialog = false
                        viewModel.createPaymentSheet(amount)
                    }
                )
            }

            // Withdraw Dialog
            if (showWithdrawDialog) {
                WithdrawDialog(
                    onDismiss = { showWithdrawDialog = false },
                    onConfirm = { amount ->
                        showWithdrawDialog = false
                        viewModel.withdraw(amount)
                    }
                )
            }
            
            // Success Snackbar - Positioned at Bottom
            paymentSuccessMessage?.let { message ->
                LaunchedEffect(message) {
                    kotlinx.coroutines.delay(3000)
                    paymentSuccessMessage = null
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Snackbar(
                        modifier = Modifier.padding(16.dp),
                        containerColor = AppGreen
                    ) {
                        Text(message, color = Color.White)
                    }
                }
            }
            
            // Error Snackbar - Positioned at Bottom
            paymentErrorMessage?.let { message ->
                LaunchedEffect(message) {
                    kotlinx.coroutines.delay(3000)
                    paymentErrorMessage = null
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Snackbar(
                        modifier = Modifier.padding(16.dp),
                        containerColor = AppRed
                    ) {
                        Text(message, color = Color.White)
                    }
                }
            }
            
            // Loading indicator
            if (paymentSheetState is PaymentSheetState.Loading || withdrawState is WithdrawState.Loading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AppBlue)
                }
            }


        }
    }
}

@Composable
fun WithdrawDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.action_withdraw)) },
        text = {
            Column {
                Text(text = "Enter amount to withdraw:")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amount = it },
                    label = { Text("Amount") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    if (amount.isNotEmpty()) {
                        onConfirm(amount)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppBlue)
            ) {
                Text("Withdraw")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = Color.White
    )
}

@Composable
fun WalletTopBar() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.ArrowBackIosNew, "Back", modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(stringResource(R.string.wallet_title), fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BalanceHeader(balance: String = "8,656.60", currency: String = "USD") {
    Column {
        Text(stringResource(R.string.wallet_balance_title), color = Color.Gray, fontSize = 16.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Determine symbol based on currency or default to $
                val symbol = if (currency.equals("GBP", ignoreCase = true)) "£" else "$"
                
                Text(symbol, color = AppBlue, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text(balance, fontSize = 42.sp, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(currency.uppercase(), fontWeight = FontWeight.Medium)
                Icon(Icons.Default.ArrowDropDown, null)
            }
        }
    }
}



@Composable
fun ActionButtons(onTopUpClick: () -> Unit = {}, onWithdrawClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(AppBlue),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.weight(1f).fillMaxHeight().clickable { onTopUpClick() },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ArrowUpward, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_top_up), color = Color.White, fontWeight = FontWeight.Bold)
        }
        VerticalDivider(modifier = Modifier.height(30.dp), color = Color.White.copy(0.5f))
        Row(
            Modifier.weight(1f).fillMaxHeight().clickable { onWithdrawClick() },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ArrowDownward, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_withdraw), color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BalanceBreakdownCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(vertical = 8.dp)) {
            BalanceDetailRow(Icons.Default.Wallet, "Total Balance", "All accounts combined", "$12,847.50", Color.Black)
            HorizontalDivider(Modifier.padding(start = 60.dp), color = Color.LightGray.copy(0.3f))
            BalanceDetailRow(Icons.Default.CheckCircle, "Available Balance", "Ready to use", "$11,920.30", AppGreen)
            HorizontalDivider(Modifier.padding(start = 60.dp), color = Color.LightGray.copy(0.3f))
            BalanceDetailRow(Icons.Default.Schedule, "Pending Balance", "Processing", "$927.20", AppOrange)
        }
    }
}

@Composable
fun BalanceDetailRow(icon: ImageVector, title: String, sub: String, amount: String, color: Color) {
    Row(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(color.copy(0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(sub, color = Color.Gray, fontSize = 12.sp)
        }
        Text(amount, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun TransactionItem(isPositive: Boolean, title: String, subtitle: String, amount: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(if(isPositive) AppGreen.copy(0.1f) else AppRed.copy(0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if(isPositive) Icons.Default.CheckCircle else Icons.Default.RemoveCircleOutline, 
                null, 
                tint = if(isPositive) AppGreen else AppRed
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(amount, fontWeight = FontWeight.Bold, color = if(isPositive) AppGreen else AppRed)
            Text("Completed", color = Color.Gray, fontSize = 12.sp)
        }
    }
}
