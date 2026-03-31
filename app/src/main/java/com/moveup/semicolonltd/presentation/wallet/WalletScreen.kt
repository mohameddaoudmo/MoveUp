package com.moveup.semicolonltd.presentation.wallet

import com.moveup.semicolonltd.presentation.common.HomeBottomNavigation
import com.moveup.semicolonltd.presentation.common.WalletBalanceShimmer
import com.moveup.semicolonltd.presentation.common.TransactionItemShimmer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.moveup.semicolonltd.R

// --- Colors ---
val AppBlue = Color(0xFF007AFF)
val AppGreen = Color(0xFF2ECC71)
val AppOrange = Color(0xFFE67E22)
val AppRed = Color(0xFFE74C3C)
val LightGrayBg = Color(0xFFF8F9FA)
val TextBlack = Color(0xFF1D1D1D)
val TextGray = Color(0xFF8E8E93)
val StatusGreen = Color(0xFF34C759)
val StatusRed = Color(0xFFFF3B30)
val StatusYellow = Color(0xFFFFCC00)

// --- Stripe Status Enum ---
enum class StripeStatus {
    Connected,
    Pending,
    Incomplete,
    NotConnected
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onMatchesClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onTopUpClick: () -> Unit = {},
    onWithdrawClick: () -> Unit = {},
    viewModel: WalletViewModel = hiltViewModel()
) {

    LaunchedEffect(Unit) {
        viewModel.loadTransactions()
        viewModel.loadBalance()
        viewModel.loadStripeConnectStatus()
    }
    val balanceState by viewModel.balanceState.collectAsState()
    val transactionsState by viewModel.transactionsState.collectAsState()
    val stripeConnectStatus by viewModel.stripeConnectStatus.collectAsState()

    @OptIn(ExperimentalMaterial3Api::class)
    val pullRefreshState = rememberPullToRefreshState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    val stripeLoginUrl by viewModel.stripeLoginUrl.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(stripeLoginUrl) {
        val url = stripeLoginUrl
        if (url == null || url.isEmpty()) return@LaunchedEffect
        if (url.startsWith("ERROR:")) {
            snackbarHostState.showSnackbar(url.removePrefix("ERROR:"))
            viewModel.clearStripeLoginUrl()
        } else {
            val intent = androidx.browser.customtabs.CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            intent.launchUrl(context, android.net.Uri.parse(url))
            viewModel.clearStripeLoginUrl()
        }
    }

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.White,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.wallet_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onHomeClick() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextBlack
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            HomeBottomNavigation(
                currentRoute = "wallet",
                onHomeClick = onHomeClick,
                onSearchClick = onSearchClick,
                onMatchesClick = onMatchesClick,
                onWalletClick = {},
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
                // 1. Balance Section
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    when (val state = balanceState) {
                        is WalletBalanceState.Success -> {
                            val balanceValue = state.data.data.balance
                            val displayBalance = if (balanceValue % 1.0 == 0.0) balanceValue.toInt().toString() else balanceValue.toString()

                            WalletBalanceHeader(
                                balance = displayBalance,
                                currency = state.data.data.currency
                            )
                        }
                        is WalletBalanceState.Loading -> {
                            WalletBalanceShimmer()
                        }
                        is WalletBalanceState.Error -> {
                            WalletBalanceHeader(balance = "--", currency = "")
                        }
                        else -> WalletBalanceHeader(balance = "--", currency = "")
                    }
                }

                // 2. Action Buttons
                item {
                    WalletActionButtonsRow(
                        onTopUpClick = onTopUpClick,
                        onWithdrawClick = onWithdrawClick
                    )
                }

                // 3. Stripe Status Card
                item {
                    when (val s = stripeConnectStatus) {
                        is StripeConnectStatusState.Loading -> {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp),
                                color = AppBlue
                            )
                        }
                        is StripeConnectStatusState.Success -> {
                            StripeStatusCard(
                                status = s.status,
                                isLoginLoading = stripeLoginUrl == "",
                                onRefresh = { viewModel.loadStripeConnectStatus() },
                                onManageAccountClick = { viewModel.fetchStripeLoginUrl() }
                            )
                        }
                    }
                }

                // 4. Transactions Title
                item {
                    Text(
                        text = stringResource(R.string.wallet_transactions_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                }

                // 5. Transaction List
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
                                Text(
                                    stringResource(R.string.wallet_no_transactions),
                                    color = Color.Gray,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            items(state.transactions.size) { index ->
                                val tx = state.transactions[index]

                                // Label per type
                                val label = when (tx.type) {
                                    "deposit"      -> stringResource(R.string.wallet_txn_top_up)
                                    "payment"      -> stringResource(R.string.wallet_txn_joined_match)
                                    "wallet_refund"-> stringResource(R.string.wallet_txn_withdraw)
                                    "match_refund" -> stringResource(R.string.wallet_txn_match_refund)
                                    else           -> tx.description.ifEmpty { tx.type }
                                }

                                // Amount display
                                val amountDisplay = "${tx.amount} ${tx.currency.uppercase()}"
                                val isCredit = tx.isCredit
                                val amountColor = if (isCredit) StatusGreen else StatusRed

                                WalletTransactionItem(
                                    title     = label,
                                    date      = tx.date,
                                    amount    = amountDisplay,
                                    status    = tx.status.replaceFirstChar { it.uppercaseChar() },
                                    amountColor = amountColor,
                                    isCredit  = isCredit
                                )
                                if (index < state.transactions.size - 1) {
                                    HorizontalDivider(
                                        color = Color.LightGray.copy(alpha = 0.4f),
                                        modifier = Modifier.padding(start = 56.dp)
                                    )
                                }
                            }
                        }
                    }
                    is TransactionHistoryState.Idle -> {}
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

        }
    }
}


// ─────────────────────────────────────────────
// Balance Header
// ─────────────────────────────────────────────
@Composable
fun WalletBalanceHeader(balance: String = "8,656.60", currency: String = "GBP") {
    Column {
        Text(
            text = stringResource(R.string.wallet_balance_title),
            color = TextGray,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack
                    )
                ) {
                    append(balance)
                }
                if (currency.isNotEmpty()) {
                    withStyle(
                        style = SpanStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppBlue
                        )
                    ) {
                        append("  ${currency.uppercase()}")
                    }
                }
            }
        )
    }
}

// ─────────────────────────────────────────────
// Action Buttons Row (Top-up / Withdraw)
// ─────────────────────────────────────────────
@Composable
fun WalletActionButtonsRow(
    onTopUpClick: () -> Unit = {},
    onWithdrawClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = AppBlue)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Top Up
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onTopUpClick() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.money_send),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.action_top_up),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Divider
            VerticalDivider(
                color = Color.White.copy(alpha = 0.3f),
                modifier = Modifier
                    .height(24.dp)
                    .width(1.dp)
            )

            // Withdraw
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onWithdrawClick() },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.withdraw),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.action_withdraw),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Stripe Status Card
// ─────────────────────────────────────────────
@Composable
fun StripeStatusCard(
    status: StripeStatus,
    isLoginLoading: Boolean = false,
    onRefresh: () -> Unit,
    onManageAccountClick: () -> Unit
) {
    val (statusText, statusColor, buttonText) = when (status) {
        StripeStatus.Connected -> Triple(stringResource(R.string.stripe_status_connected), StatusGreen, stringResource(R.string.stripe_manage_account))
        StripeStatus.Pending -> Triple(stringResource(R.string.stripe_status_pending), StatusRed, stringResource(R.string.stripe_manage_account))
        StripeStatus.Incomplete -> Triple(stringResource(R.string.stripe_status_incomplete), StatusYellow, stringResource(R.string.stripe_manage_account))
        StripeStatus.NotConnected -> Triple(stringResource(R.string.stripe_status_not_connected), TextGray, stringResource(R.string.stripe_connect_button))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LightGrayBg)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Stripe Logo placeholder
                    Box(
                        modifier = Modifier
                            .size(width = 50.dp, height = 30.dp)
                            .background(AppBlue, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "stripe",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(stringResource(R.string.stripe_prefix) + " ", color = TextBlack, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(statusText, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = TextBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.Black.copy(alpha = 0.05f))
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onManageAccountClick,
                enabled = !isLoginLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                if (isLoginLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(buttonText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
// Transaction Item — matches image design
// ─────────────────────────────────────────────
@Composable
fun WalletTransactionItem(
    title: String,
    date: String,
    amount: String,
    status: String,
    amountColor: Color,
    isCredit: Boolean
) {
    val iconBg   = if (isCredit) Color(0xFFE6F9EE) else Color(0xFFFFE9E9)
    val iconTint = if (isCredit) Color(0xFF22C55E) else Color(0xFFEF4444)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // +/- icon square
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(iconBg, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isCredit) "+" else "-",
                color = iconTint,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 20.sp
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Title + date
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = TextBlack,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = date,
                color = TextGray,
                fontSize = 13.sp
            )
        }

        // Amount + status
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = amount,
                fontWeight = FontWeight.Bold,
                color = amountColor,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = status,
                color = TextGray,
                fontSize = 12.sp
            )
        }
    }
}



