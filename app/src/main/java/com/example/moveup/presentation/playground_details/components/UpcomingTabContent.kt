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
fun UpcomingTabContent(
    upcomingMatches: com.example.moveup.domain.model.PaginatedMatches?,
    onPageChange: (Int) -> Unit
) {
    if (upcomingMatches == null) {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
             CircularProgressIndicator()
        }
        return
    }

    if (upcomingMatches.matches.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
            Text("No upcoming matches found.", color = Color.Gray)
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        upcomingMatches.matches.forEach { match ->
            // Determine status color based on status (e.g., "open" -> Green, "closed" -> Red)
            val statusColor = if (match.status.equals("open", ignoreCase = true)) SuccessGreen else ErrorRed
            UpcomingCard(
                match = match,
                statusColor = statusColor
            )
        }
        
        // Pagination Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pagination = upcomingMatches.pagination
            if (pagination.prevPageUrl != null || pagination.nextPageUrl != null) {
                Button(
                    onClick = { onPageChange(pagination.currentPage - 1) },
                    enabled = pagination.prevPageUrl != null,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("Prev")
                }
                
                Text(
                    "Page ${pagination.currentPage} of ${pagination.totalPages}",
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Button(
                    onClick = { onPageChange(pagination.currentPage + 1) },
                    enabled = pagination.nextPageUrl != null,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text("Next")
                }
            }
        }
    }
}

@Composable
fun UpcomingCard(match: com.example.moveup.domain.model.Match, statusColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F1F1))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(match.name, fontWeight = FontWeight.Bold)
                Surface(color = statusColor.copy(0.1f), shape = RoundedCornerShape(20.dp)) {
                    Text(match.status, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, null, Modifier.size(16.dp), Color.Gray)
                // Combine date and time
                Text(" ${match.date}, ${match.startTime}", color = Color.Gray, fontSize = 13.sp)
                Spacer(modifier = Modifier.weight(1f))
            }
             Spacer(modifier = Modifier.height(4.dp))
             Text("Price: ${match.price}", color = StarYellow, fontWeight = FontWeight.Bold, fontSize = 16.sp)

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                Text("View Match", color = Color.Black)
            }
        }
    }
}
