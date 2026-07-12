package com.moveup.semicolonltd.presentation.wallet

import com.moveup.semicolonltd.presentation.common.HomeBottomNavigation
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import com.moveup.semicolonltd.presentation.common.WalletBalanceShimmer
import com.moveup.semicolonltd.presentation.common.TransactionItemShimmer
import com.moveup.semicolonltd.presentation.common.PremiumBottomNavigation
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*

import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel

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

/** KMP-safe: formats a Double to 2 decimal places (e.g. 1234.5 -> "1234.50") */
fun Double.formatAmount(): String {
    val isNegative = this < 0.0
    val abs = if (isNegative) -this else this
    val whole = abs.toLong()
    val frac = ((abs - whole) * 100 + 0.5).toLong().coerceIn(0, 99)
    return (if (isNegative) "-" else "") + whole + "." + frac.toString().padStart(2, '0')
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onMatchesClick: () -> Unit = {},
    onPlaygroundsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onTopUpClick: () -> Unit = {},
    onWithdrawClick: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    viewModel: WalletViewModel = koinViewModel()
) {

    LaunchedEffect(Unit) {
        viewModel.loadTransactions()
        viewModel.loadBalance()
        viewModel.loadStripeConnectStatus()
    }
    val userRole by viewModel.userRole.collectAsState()
    val isGuest by viewModel.isGuest.collectAsState()
    val balanceState by viewModel.balanceState.collectAsState()
    val transactionsState by viewModel.transactionsState.collectAsState()
    val stripeConnectStatus by viewModel.stripeConnectStatus.collectAsState()
    val connectBalanceState by viewModel.connectBalanceState.collectAsState()

    val isManager = userRole == "MANAGER" || userRole == "PLAYGROUNDMASTER"

    @OptIn(ExperimentalMaterial3Api::class)
    val pullRefreshState = rememberPullToRefreshState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    val stripeLoginUrl by viewModel.stripeLoginUrl.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(stripeLoginUrl) {
        val url = stripeLoginUrl
        if (url == null || url.isEmpty()) return@LaunchedEffect
        if (url.startsWith("ERROR:")) {
            snackbarHostState.showSnackbar(url.removePrefix("ERROR:"))
            viewModel.clearStripeLoginUrl()
        } else {
            com.moveup.semicolonltd.util.openUrl(url)
            viewModel.clearStripeLoginUrl()
        }
    }

    if (isGuest) {
        GuestWalletContent(
            onHomeClick = onHomeClick,
            onLoginClick = onLoginClick,
            onSearchClick = onSearchClick,
            onMatchesClick = onMatchesClick,
            onProfileClick = { onLoginClick() }
        )
    } else if (isManager) {
        ManagerWalletContent(
            balanceState = balanceState,
            transactionsState = transactionsState,
            stripeConnectStatus = stripeConnectStatus,
            isRefreshing = isRefreshing,
            stripeLoginUrl = stripeLoginUrl,
            onRefresh = { viewModel.refresh() },
            onManageAccountClick = { viewModel.fetchStripeLoginUrl() },
            onHomeClick = onHomeClick,
            onMatchesClick = onMatchesClick,
            onPlaygroundsClick = onPlaygroundsClick,
            onWalletClick = {},
            onProfileClick = onProfileClick,
            connectBalanceState = connectBalanceState,
            snackbarHostState = snackbarHostState
        )
    } else {
        PlayerWalletContent(
            balanceState = balanceState,
            transactionsState = transactionsState,
            stripeConnectStatus = stripeConnectStatus,
            isRefreshing = isRefreshing,
            stripeLoginUrl = stripeLoginUrl,
            onRefresh = { viewModel.refresh() },
            onManageAccountClick = { viewModel.fetchStripeLoginUrl() },
            onHomeClick = onHomeClick,
            onSearchClick = onSearchClick,
            onMatchesClick = onMatchesClick,
            onProfileClick = onProfileClick,
            onTopUpClick = onTopUpClick,
            onWithdrawClick = onWithdrawClick,
            connectBalanceState = connectBalanceState,
            snackbarHostState = snackbarHostState
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuestWalletContent(
    onHomeClick: () -> Unit,
    onLoginClick: () -> Unit,
    onSearchClick: () -> Unit,
    onMatchesClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val BackgroundColor = Color(0xFFF9F9F9)
    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        containerColor = BackgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.wallet_title),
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
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundColor)
            )
        },
        bottomBar = {
            HomeBottomNavigation(
                currentRoute = "wallet",
                onHomeClick = onHomeClick,
                onSearchClick = onSearchClick,
                onMatchesClick = onMatchesClick,
                onPlaygroundsClick = {},
                onWalletClick = {},
                onProfileClick = onProfileClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = TextGray,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(Res.string.hello_guest),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Please login to view your wallet",
                    fontSize = 14.sp,
                    color = TextGray
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onLoginClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AppBlue)
                ) {
                    Text("Login", color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerWalletContent(
    balanceState: WalletBalanceState,
    transactionsState: TransactionHistoryState,
    stripeConnectStatus: StripeConnectStatusState,
    isRefreshing: Boolean,
    stripeLoginUrl: String?,
    onRefresh: () -> Unit,
    onManageAccountClick: () -> Unit,
    onHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onMatchesClick: () -> Unit,
    onPlaygroundsClick: () -> Unit = {},
    onProfileClick: () -> Unit,
    onTopUpClick: () -> Unit,
    onWithdrawClick: () -> Unit,
    connectBalanceState: ConnectBalanceState,
    snackbarHostState: SnackbarHostState
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val pullRefreshState = rememberPullToRefreshState()
    
    // UI Colors
    val BackgroundColor = Color(0xFFF9F9F9)
    val PrimaryWalletBlue = Color(0xFF007AFF)

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = BackgroundColor,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.wallet_title),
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
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundColor)
            )
        },
        bottomBar = {
            HomeBottomNavigation(
                currentRoute = "wallet",
                onHomeClick = onHomeClick,
                onSearchClick = onSearchClick,
                onMatchesClick = onMatchesClick,
                onPlaygroundsClick = onPlaygroundsClick,
                onWalletClick = {},
                onProfileClick = onProfileClick
            )
        }
    ) { paddingValues ->
        com.moveup.semicolonltd.presentation.common.KmpPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullRefreshState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // 1. Balance Section
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Column {
                        Text(
                            text = stringResource(Res.string.wallet_balance_title),
                            color = TextGray,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                        ) {
                            val balanceValue = (balanceState as? WalletBalanceState.Success)?.data?.data?.balance ?: 0.0
                            val currency = (balanceState as? WalletBalanceState.Success)?.data?.data?.currency ?: "GBP"
                            val displayBalance = if (balanceValue % 1.0 == 0.0) balanceValue.toInt().toString() else balanceValue.formatAmount()

                            Text(
                                text = displayBalance,
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextBlack,
                                modifier = Modifier.alignByBaseline()
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currency.uppercase(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryWalletBlue,
                                modifier = Modifier.alignByBaseline()
                            )
                        }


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
                    val status = (stripeConnectStatus as? StripeConnectStatusState.Success)?.status ?: StripeStatus.NotConnected
                    Column(modifier = Modifier.fillMaxWidth()) {
                        StripeStatusCard(
                            status = status,
                            isLoginLoading = stripeLoginUrl == "",
                            onRefresh = onRefresh,
                            onManageAccountClick = onManageAccountClick
                        )
                        
                        if (status == StripeStatus.Connected) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .align(Alignment.Start)
                                    .clickable { showBottomSheet = true }
                                    .padding(vertical = 8.dp)
                            )
                            {
                                Text(
                                    text = stringResource(Res.string.label_view_balance_details),
                                    color = PrimaryWalletBlue,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = PrimaryWalletBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // 4. Transactions Title
                item {
                    Text(
                        text = stringResource(Res.string.wallet_transactions_title),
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
                                    stringResource(Res.string.wallet_no_transactions),
                                    color = Color.Gray,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            items(state.transactions.size) { index ->
                                val tx = state.transactions[index]

                                // Label per type
                                val label = when (tx.type) {
                                    "deposit"      -> stringResource(Res.string.wallet_txn_top_up)
                                    "payment"      -> stringResource(Res.string.wallet_txn_joined_match)
                                    "wallet_refund"-> stringResource(Res.string.wallet_txn_withdraw)
                                    "match_refund" -> stringResource(Res.string.wallet_txn_match_refund)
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

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = Color.White,
                dragHandle = { BottomSheetDefaults.DragHandle() }
            ) {
                val available = (connectBalanceState as? ConnectBalanceState.Success)?.data?.data?.available?.firstOrNull()?.amount ?: 0.0
                val pending = (connectBalanceState as? ConnectBalanceState.Success)?.data?.data?.pending?.firstOrNull()?.amount ?: 0.0
                val currency = (connectBalanceState as? ConnectBalanceState.Success)?.data?.data?.available?.firstOrNull()?.currency ?: "GBP"

                BalanceDetailsSheetContent(
                    balance = available,
                    pendingBalance = pending,
                    currency = currency.uppercase(),
                    onDone = { showBottomSheet = false }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerWalletContent(
    balanceState: WalletBalanceState,
    transactionsState: TransactionHistoryState,
    stripeConnectStatus: StripeConnectStatusState,
    isRefreshing: Boolean,
    stripeLoginUrl: String?,
    onRefresh: () -> Unit,
    onManageAccountClick: () -> Unit,
    onHomeClick: () -> Unit,
    onMatchesClick: () -> Unit,
    onPlaygroundsClick: () -> Unit,
    onWalletClick: () -> Unit,
    onProfileClick: () -> Unit,
    connectBalanceState: ConnectBalanceState,
    snackbarHostState: SnackbarHostState
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val pullRefreshState = rememberPullToRefreshState()

    // Specific Colors for the new design
    val BackgroundColor = Color(0xFFF9F9F9)
    val PrimaryWalletBlue = Color(0xFF007AFF)
    val DividerColor = Color(0xFFE5E5EA)
    val StripeBlue = Color(0xFF0074D4)

    Scaffold(
        containerColor = BackgroundColor,
        modifier = Modifier.systemBarsPadding(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp, start = 8.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onHomeClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextBlack
                    )
                }
                Text(
                    text = stringResource(Res.string.wallet_title),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        },
        bottomBar = {
            PremiumBottomNavigation(
                currentRoute = "wallet_screen",
                onHomeClick = onHomeClick,
                onMatchesClick = onMatchesClick,
                onPlaygroundsClick = onPlaygroundsClick,
                onWalletClick = onWalletClick,
                onProfileClick = onProfileClick
            )
        }
    ) { paddingValues ->

        com.moveup.semicolonltd.presentation.common.KmpPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullRefreshState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // 1. Balance Section
                item {
                    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                        Text(
                            text = stringResource(Res.string.wallet_balance_title),
                            color = TextGray,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                        ) {
                            val balanceValue = (balanceState as? WalletBalanceState.Success)?.data?.data?.balance ?: 0.0
                            val currency = (balanceState as? WalletBalanceState.Success)?.data?.data?.currency ?: "GBP"
                            val displayBalance = if (balanceValue % 1.0 == 0.0) balanceValue.toInt().toString() else balanceValue.formatAmount()

                            Text(
                                text = displayBalance,
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextBlack,
                                modifier = Modifier.alignByBaseline()
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = currency.uppercase(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryWalletBlue,
                                modifier = Modifier.alignByBaseline()
                            )
                        }

                        // View Balance Details link was moved below the Stripe status card.
                    }
                }

                // 2. Stripe Connected Card
                item {
                    val status = (stripeConnectStatus as? StripeConnectStatusState.Success)?.status ?: StripeStatus.NotConnected
                    
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .background(StripeBlue, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.label_stripe_lowercase),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(12.dp))
                                    
                                    val (statusText, statusColor) = when (status) {
                                        StripeStatus.Connected -> stringResource(Res.string.stripe_status_connected) to StatusGreen
                                        StripeStatus.Pending -> stringResource(Res.string.stripe_status_pending) to StatusRed
                                        StripeStatus.Incomplete -> stringResource(Res.string.stripe_status_incomplete) to StatusYellow
                                        StripeStatus.NotConnected -> stringResource(Res.string.stripe_status_not_connected) to TextGray
                                    }

                                    Text(text = stringResource(Res.string.stripe_prefix) + " ", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = TextBlack)
                                    Text(text = statusText, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = statusColor)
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

                            Spacer(modifier = Modifier.height(20.dp))
                            HorizontalDivider(color = DividerColor, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = onManageAccountClick,
                                enabled = stripeLoginUrl == null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryWalletBlue)
                            ) {
                                if (stripeLoginUrl == "") {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    val btnText = if (status == StripeStatus.NotConnected) stringResource(Res.string.label_connect_account) else stringResource(Res.string.stripe_manage_account)
                                    Text(text = btnText, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                    
                    if (status == StripeStatus.Connected) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .wrapContentWidth(Alignment.Start)
                                .clickable { showBottomSheet = true }
                                .padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.label_view_balance_details),
                                color = PrimaryWalletBlue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = PrimaryWalletBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // 3. Transactions Header
                item {
                    Text(
                        text = stringResource(Res.string.wallet_transactions_title),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 12.dp)
                    )
                }

                // 4. Transactions List
                when (val state = transactionsState) {
                    is TransactionHistoryState.Loading -> {
                        items(5) { TransactionItemShimmer() }
                    }
                    is TransactionHistoryState.Success -> {
                        itemsIndexed(state.transactions) { index, transaction ->
                            val label = when (transaction.type) {
                                "deposit"      -> stringResource(Res.string.wallet_txn_top_up)
                                "payment"      -> stringResource(Res.string.wallet_txn_joined_match)
                                "wallet_refund"-> stringResource(Res.string.wallet_txn_withdraw)
                                "match_refund" -> stringResource(Res.string.wallet_txn_match_refund)
                                else           -> transaction.description.ifEmpty { transaction.type }
                            }
                            
                            ManagerTransactionRow(
                                title = label,
                                date = transaction.date,
                                amount = "${if (transaction.isCredit) "+" else "-"}${transaction.amount} ${transaction.currency.uppercase()}",
                                status = transaction.status.replaceFirstChar { it.uppercaseChar() },
                                isSuccess = transaction.isCredit,
                                type = transaction.type
                            )
                            if (index < state.transactions.size - 1) {
                                HorizontalDivider(
                                    color = DividerColor,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }
                        }
                    }
                    else -> {
                        item { Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) { Text(stringResource(Res.string.wallet_no_transactions)) } }
                    }
                }
            }
        }

        if (showBottomSheet) {
            val balanceValue = (balanceState as? WalletBalanceState.Success)?.data?.data?.balance ?: 0.0
            val currency = (balanceState as? WalletBalanceState.Success)?.data?.data?.currency ?: "GBP"

            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = Color.White,
                dragHandle = { BottomSheetDefaults.DragHandle() }
            ) {
                val available = (connectBalanceState as? ConnectBalanceState.Success)?.data?.data?.available?.firstOrNull()?.amount ?: 0.0
                val pending = (connectBalanceState as? ConnectBalanceState.Success)?.data?.data?.pending?.firstOrNull()?.amount ?: 0.0
                val currency = (connectBalanceState as? ConnectBalanceState.Success)?.data?.data?.available?.firstOrNull()?.currency ?: "GBP"

                BalanceDetailsSheetContent(
                    balance = available,
                    pendingBalance = pending,
                    currency = currency.uppercase(),
                    onDone = { showBottomSheet = false }
                )
            }
        }
    }
}

@Composable
fun ManagerTransactionRow(
    title: String,
    date: String,
    amount: String,
    status: String,
    isSuccess: Boolean,
    type: String
) {
    val BackgroundColor = Color(0xFFF9F9F9)
    val SuccGreen = Color(0xFF34C759)
    val LightSuccGreen = Color(0xFFE8F5E9)
    val DangRed = Color(0xFFFF3B30)
    val LightDangRed = Color(0xFFFFEBEE)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BackgroundColor)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val bgColor = if (isSuccess) LightSuccGreen else LightDangRed
        val iconColor = if (isSuccess) SuccGreen else DangRed
        val iconVector = when (type) {
            "wallet_refund" -> Icons.AutoMirrored.Filled.CallMade
            else -> if (isSuccess) Icons.Default.Check else Icons.Default.Close
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .background(bgColor, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = date,
                fontSize = 13.sp,
                color = TextGray
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = amount,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = iconColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = status,
                fontSize = 13.sp,
                color = TextGray
            )
        }
    }
}

@Composable
fun BalanceDetailsSheetContent(
    balance: Double,
    pendingBalance: Double,
    currency: String,
    onDone: () -> Unit
) {
    val totalBalance = balance + pendingBalance
    val PrimaryWalletBlue = Color(0xFF007AFF)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(Res.string.label_balance_details),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = null,
                tint = TextBlack,
                modifier = Modifier.size(24.dp)
            )
        }

        // Cards Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(0.5.dp, Color(0xFFF2F2F7))
        ) {
            Column {
                // Total Balance Row
                BalanceDetailRow(
                    title = stringResource(Res.string.label_total_balance),
                    subtitle = stringResource(Res.string.label_all_accounts_combined),
                    amount = totalBalance.formatAmount(),
                    currency = currency,
                    icon = Icons.Default.AccountBalanceWallet,
                    iconTint = PrimaryWalletBlue,
                    iconBg = PrimaryWalletBlue.copy(alpha = 0.1f),
                    amountColor = TextBlack
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF2F2F7), thickness = 0.5.dp)

                // Available Balance Row
                BalanceDetailRow(
                    title = stringResource(Res.string.label_available_balance),
                    subtitle = stringResource(Res.string.label_ready_to_use),
                    amount = balance.formatAmount(),
                    currency = currency,
                    icon = Icons.Default.CheckCircle,
                    iconTint = Color(0xFF34C759),
                    iconBg = Color(0xFF34C759).copy(alpha = 0.1f),
                    amountColor = Color(0xFF34C759)
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFF2F2F7), thickness = 0.5.dp)

                // Pending Balance Row
                BalanceDetailRow(
                    title = stringResource(Res.string.label_pending_balance),
                    subtitle = stringResource(Res.string.label_processing),
                    amount = pendingBalance.formatAmount(),
                    currency = currency,
                    icon = Icons.Outlined.Schedule,
                    iconTint = Color(0xFFFF9500),
                    iconBg = Color(0xFFFF9500).copy(alpha = 0.1f),
                    amountColor = Color(0xFFFF9500)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Close Button
        OutlinedButton(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, PrimaryWalletBlue),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFF8F9FF))
        ) {
            Text(
                stringResource(Res.string.action_cancel), // Reusing Cancel for "Close" as per design
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = PrimaryWalletBlue
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun BalanceDetailRow(
    title: String,
    subtitle: String,
    amount: String,
    currency: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    amountColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(iconBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = TextGray
            )
        }

        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Black)) {
                    append("$") // The design uses $ prefix but we can use currency if needed. User image shows $ prepended.
                }
                withStyle(SpanStyle(fontWeight = FontWeight.Black)) {
                    append(amount)
                }
            },
            fontSize = 18.sp,
            color = amountColor
        )
    }
}


// ─────────────────────────────────────────────
// Balance Header
// ─────────────────────────────────────────────
@Composable
fun WalletBalanceHeader(balance: String = "8,656.60", currency: String = "GBP") {
    Column {
        Text(
            text = stringResource(Res.string.wallet_balance_title),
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
                        painter = painterResource(Res.drawable.money_send),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        stringResource(Res.string.action_top_up),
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
                        painter = painterResource(Res.drawable.withdraw),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        stringResource(Res.string.action_withdraw),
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
        StripeStatus.Connected -> Triple(stringResource(Res.string.stripe_status_connected), StatusGreen, stringResource(Res.string.stripe_manage_account))
        StripeStatus.Pending -> Triple(stringResource(Res.string.stripe_status_pending), StatusRed, stringResource(Res.string.stripe_manage_account))
        StripeStatus.Incomplete -> Triple(stringResource(Res.string.stripe_status_incomplete), StatusYellow, stringResource(Res.string.stripe_manage_account))
        StripeStatus.NotConnected -> Triple(stringResource(Res.string.stripe_status_not_connected), TextGray, stringResource(Res.string.stripe_connect_button))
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

                    Text(stringResource(Res.string.stripe_prefix) + " ", color = TextBlack, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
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





