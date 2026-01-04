package com.example.moveup.presentation.wallet

import com.example.moveup.presentation.common.HomeBottomNavigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowDropDown

// Colors
val AppBlue = Color(0xFF007AFF)
val AppGreen = Color(0xFF2ECC71)
val AppOrange = Color(0xFFE67E22)
val AppRed = Color(0xFFE74C3C)
val LightGrayBg = Color(0xFFF8F9FA)

@Composable
fun WalletScreen(
    onHomeClick: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onSportsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Scaffold(
        modifier = Modifier.systemBarsPadding(),

        containerColor = LightGrayBg,
        topBar = { WalletTopBar() },
        bottomBar = { 
            HomeBottomNavigation(
                currentRoute = "wallet",
                onHomeClick = onHomeClick,
                onSearchClick = onSearchClick,
                onSportsClick = onSportsClick,
                onWalletClick = {}, // Already on wallet
                onProfileClick = onProfileClick
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item { BalanceHeader() }
            item { ActionButtons() }
            item { BalanceBreakdownCard() }
            item { Text("Transactions", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            
            // Transaction List
            items(10) { index ->
                TransactionItem(
                    isPositive = index % 2 == 0,
                    title = if (index % 2 == 0) "Payment Received" else "Sports Equipment",
                    subtitle = if (index % 2 == 0) "From Duha Osama" else "Nike Store Purchase",
                    amount = if (index % 2 == 0) "+ $08" else "-$350.00"
                )
                if (index < 9) HorizontalDivider(color = Color.LightGray.copy(0.3f))
            }
        }
    }
}



@Composable
fun WalletTopBar() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.ArrowBackIosNew, "Back", modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text("My Wallet", fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BalanceHeader() {
    Column {
        Text("My Balance", color = Color.Gray, fontSize = 16.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$", color = AppBlue, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Text("8,656.60", fontSize = 42.sp, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("USD", fontWeight = FontWeight.Medium)
                Icon(Icons.Default.ArrowDropDown, null)
            }
        }
    }
}

@Composable
fun ActionButtons() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(AppBlue),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.weight(1f).fillMaxHeight().clickable { },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ArrowUpward, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("Top-up", color = Color.White, fontWeight = FontWeight.Bold)
        }
        VerticalDivider(modifier = Modifier.height(30.dp), color = Color.White.copy(0.5f))
        Row(
            Modifier.weight(1f).fillMaxHeight().clickable { },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ArrowDownward, null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text("Withdraw", color = Color.White, fontWeight = FontWeight.Bold)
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
