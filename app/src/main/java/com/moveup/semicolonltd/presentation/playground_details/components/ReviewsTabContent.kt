package com.moveup.semicolonltd.presentation.playground_details.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.moveup.semicolonltd.R

@Composable
fun ReviewsTabContent(
    reviews: com.moveup.semicolonltd.domain.model.PaginatedReviews?,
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
            Text(stringResource(R.string.msg_no_reviews), color = Color.Gray)
        }
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        reviews.reviews.forEach { review ->
            PlayerReviewCard(review)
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
                    Text(stringResource(R.string.action_prev))
                }
                
                Text(
                    stringResource(R.string.format_page_pagination, pagination.currentPage, pagination.totalPages),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                androidx.compose.material3.Button(
                    onClick = { onPageChange(pagination.currentPage + 1) },
                    enabled = pagination.nextPageUrl != null,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(stringResource(R.string.action_next))
                }
            }
        }
    }
}

@Composable
fun PlayerReviewCard(review: com.moveup.semicolonltd.domain.model.Review) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp)
    ) {
        // --- Header Row (Image, Name/Role, Stars) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Profile Image
            coil.compose.AsyncImage(
                model = coil.request.ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
                    .data(review.user.image)
                    .crossfade(true)
                    .placeholder(com.moveup.semicolonltd.R.drawable.profileguest)
                    .error(com.moveup.semicolonltd.R.drawable.profileguest)
                    .build(),
                contentDescription = "Profile Picture",
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray)
            )

            Spacer(modifier = Modifier.width(12.dp))

            // 2. Name and Role Column
            Column {
                Text(
                    text = review.user.name,
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = review.user.role, 
                    color = Color(0xFF2ECC71), // The specific green color
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.weight(1f)) // Pushes stars to the right

            // 3. Stars Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp) // Spacing between stars
            ) {
                repeat(5) { i ->
                    val rating = review.rating ?: 0
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (i < rating) Color(0xFFFFC107) else Color.LightGray, // The specific yellow/gold color
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- Review Text ---
        if (!review.comment.isNullOrEmpty()) {
            Text(
                text = "“${review.comment}”",
                color = Color(0xFF666666), // Dark gray color
                fontSize = 13.sp,
                lineHeight = 20.sp // Adds spacing between lines of text
            )
        }
        
        // Optional Divider if you want separation between list items inside the column parent
        Divider(modifier = Modifier.padding(top = 16.dp), color = Color(0xFFF1F1F1))
    }
}
