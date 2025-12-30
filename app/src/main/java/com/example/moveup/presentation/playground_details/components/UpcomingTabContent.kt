package com.example.moveup.presentation.playground_details.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val SuccessGreen = Color(0xFF4CD964)
val ErrorRed = Color(0xFFFF3B30)
val StarYellow = Color(0xFFFFCC00)

@Composable
fun UpcomingTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        UpcomingCard("Approved", SuccessGreen)
        UpcomingCard("Not Completed", ErrorRed)
        UpcomingCard("Approved", SuccessGreen)
    }
}

@Composable
fun UpcomingCard(status: String, statusColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F1F1))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Friday Night League", fontWeight = FontWeight.Bold)
                Surface(color = statusColor.copy(0.1f), shape = RoundedCornerShape(20.dp)) {
                    Text(status, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, null, Modifier.size(16.dp), Color.Gray)
                Text(" Apr 5, 2024 , 2:00 PM", color = Color.Gray, fontSize = 13.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text("$12", color = StarYellow, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                Text("View Playground", color = Color.Black)
            }
        }
    }
}
