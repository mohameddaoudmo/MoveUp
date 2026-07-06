package com.moveup.semicolonltd.presentation.playground_dashboard.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moveup.semicolonltd.presentation.playground_dashboard.model.GameSession

@Composable
fun GameCard(game: GameSession) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F1F1)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(game.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Surface(color = game.status.containerColor, shape = RoundedCornerShape(20.dp)) {
                    Text(game.status.label, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp), color = game.status.color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, null, Modifier.size(16.dp), Color.Gray)
                Text(" ${game.date} , ${game.time}", color = Color.Gray, fontSize = 13.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text(game.price, color = Color(0xFFFFC107), fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, Modifier.size(16.dp), Color.Gray)
                Text(" ${game.type} @${game.location}", color = Color.Gray, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(8.dp)) {
                Text("View Details", color = Color.Black)
            }
        }
    }
}
