package com.moveup.semicolonltd.presentation.playground_details.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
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
    upcomingMatches: com.moveup.semicolonltd.domain.model.PaginatedMatches?,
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
            MatchCardItem(match = match)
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
fun MatchCardItem(match: com.moveup.semicolonltd.domain.model.Match) {
    // Custom Colors based on the image
    val BadgeGreen = Color(0xFF3DD56D) // Bright green for "Approved"
    val PriceGold = Color(0xFFFFC400) // Gold/Yellow for price
    val TextGrey = Color(0xFF9E9E9E) // Standard grey for secondary text
    val CardBackground = Color.White

    Card(
        modifier = Modifier
            .fillMaxWidth()
            // Removed outer padding 16.dp to let the parent List control spacing if needed, 
            // but preserving internal look. Parent uses SpacedBy(16.dp).
            ,
        shape = RoundedCornerShape(16.dp), // Rounded corners
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp) // Inner content padding
        ) {
            // --- Top Row: Title and Badge ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                // Approved Badge (Using status)
                Box(
                    modifier = Modifier
                        .background(color = BadgeGreen, shape = RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = match.status.capitalize(),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- Middle Row 1: Date and Price ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Outlined.Schedule,
                    contentDescription = "Time",
                    tint = TextGrey,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                // Format: Apr 5, 2024 , 2:00 PM : 3:00 PM
                // We have date YYYY-MM-DD and time HH:MM:SS.
                // For simplicity displaying as is or we can parse. 
                // Displaying raw string from model for now as provided in example format.
                Text(
                    text = "${match.date} , ${match.startTime} : ${match.endTime}",
                    fontSize = 13.sp,
                    color = TextGrey,
                    modifier = Modifier.weight(1f) // Push price to the end
                )
                // Format price with currency (e.g. USD12 or 12 USD or EGP 12)
                // Use match.currency if available or default
                // Example request: "USD12"
                Text(
                    text = "${"USD"}${match.price}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PriceGold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- Middle Row 2: Organizer Info ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Outlined.Person,
                    contentDescription = "Person",
                    tint = TextGrey,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                // "5 a side @Mohamed alaa"
                Text(
                    text = "${match.playersPerSide} a side @${match.organizer.firstName} ${match.organizer.lastName}",
                    fontSize = 13.sp,
                    color = TextGrey
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- Bottom Row: Button ---
            OutlinedButton(
                onClick = { /* Handle Click */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFE0E0E0)), // Light grey border
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = "View Match",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
