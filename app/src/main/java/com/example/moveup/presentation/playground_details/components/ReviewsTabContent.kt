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
fun ReviewsTabContent(
    reviews: com.example.moveup.domain.model.PaginatedReviews?,
    onPageChange: (Int) -> Unit
) {
    if (reviews == null) {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
             androidx.compose.material3.CircularProgressIndicator()
        }
        return
    }

    if (reviews.reviews.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
            Text("No reviews yet.", color = Color.Gray)
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        reviews.reviews.forEach { review ->
            ReviewItem(review)
        }
        
        // Pagination Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val pagination = reviews.pagination
            if (pagination.prevPageUrl != null || pagination.nextPageUrl != null) {
                androidx.compose.material3.Button(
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

                androidx.compose.material3.Button(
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
fun ReviewItem(review: com.example.moveup.domain.model.Review) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // User Image or Placeholder
                val imageModifier = Modifier.size(40.dp).background(Color.LightGray, CircleShape)
                Box(modifier = imageModifier)
                // For now just placeholder as discussed, since we don't have AsyncImage setup confirmed or imported here.
                // If we want to use AsyncImage, we'd need coil import.
                
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(review.user.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(review.user.role, color = Color(0xFF4CD964), fontSize = 12.sp)
                }
            }
            Row {
                repeat(5) { i ->
                    val rating = review.rating ?: 0
                    Icon(
                        imageVector = Icons.Default.Star, 
                        contentDescription = null, 
                        tint = if(i < rating) Color(0xFFFFCC00) else Color.LightGray, 
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        if (!review.comment.isNullOrEmpty()) {
            Text(
                "\"${review.comment}\"",
                modifier = Modifier.padding(top = 8.dp),
                fontSize = 13.sp,
                color = Color.DarkGray,
                lineHeight = 18.sp
            )
        }
        Divider(modifier = Modifier.padding(top = 16.dp), color = Color(0xFFF1F1F1))
    }
}
