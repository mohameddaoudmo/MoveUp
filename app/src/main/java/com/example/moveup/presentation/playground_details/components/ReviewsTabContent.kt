package com.example.moveup.presentation.playground_details.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ReviewsTabContent() {
    val reviews = listOf(
        ReviewData("Duha Osama", "Midfielder", 5, "Great player! Always focused..."),
        ReviewData("Ahmed Emam", "Midfielder", 5, "Very skilled and super cooperative..."),
        ReviewData("Nasr", "Midfielder", 2, "Good effort, but needs to improve...")
    )
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        reviews.forEach { ReviewItem(it) }
    }
}

data class ReviewData(val name: String, val pos: String, val rating: Int, val text: String)

@Composable
fun ReviewItem(data: ReviewData) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).background(Color.LightGray, CircleShape))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(data.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(data.pos, color = Color(0xFF4CD964), fontSize = 12.sp)
                }
            }
            Row {
                repeat(5) { i ->
                    Icon(Icons.Default.Star, null, tint = if(i < data.rating) Color(0xFFFFCC00) else Color.LightGray, modifier = Modifier.size(18.dp))
                }
            }
        }
        Text(
            "\"${data.text}\"",
            modifier = Modifier.padding(top = 8.dp),
            fontSize = 13.sp,
            color = Color.DarkGray,
            lineHeight = 18.sp
        )
        Divider(modifier = Modifier.padding(top = 16.dp), color = Color(0xFFF1F1F1))
    }
}
