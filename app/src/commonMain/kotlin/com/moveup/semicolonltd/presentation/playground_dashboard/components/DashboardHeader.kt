package com.moveup.semicolonltd.presentation.playground_dashboard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun DashboardHeader() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                "My Dashboard", 
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF007AFF))
            )
            Text("Welcome Duha !", color = Color.Gray)
        }
        Box {
            Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(28.dp))
            Box(
                modifier = Modifier.size(8.dp).background(Color.Red, CircleShape)
                    .align(Alignment.TopEnd).offset(x = (-2).dp, y = 2.dp)
            )
        }
    }
}
