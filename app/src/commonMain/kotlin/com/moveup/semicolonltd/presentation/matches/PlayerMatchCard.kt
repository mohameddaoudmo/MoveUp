package com.moveup.semicolonltd.presentation.matches

import androidx.compose.foundation.BorderStroke
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.presentation.common.DateFormatter

@Composable
fun PlayerMatchCard(
    match: Match,
    onViewDetails: () -> Unit
) {
    val BadgeGreen = Color(0xFFE8F5E9)
    val BadgeGreenText = Color(0xFF4CAF50)
    val BadgeYellow = Color(0xFFFFF9C4)
    val BadgeYellowText = Color(0xFFFBC02D)
    val BadgeRed = Color(0xFFFFEBEE)
    val BadgeRedText = Color(0xFFF44336)
    val PriceGold = Color(0xFFFFC400)
    val TextGrey = Color(0xFF9E9E9E)
    val CardBackground = Color.White
    val BorderColor = Color(0xFFE0E0E0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp)
            .clickable { onViewDetails() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            // 1. Header: Icon, Title, Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Football Icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF5F5F5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource( Res.drawable.football),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = Color.Unspecified
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = match.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )

                // Status Badge
                StatusBadge(status = match.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Info Rows and Price
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    // Date & Time
                    InfoRow(
                        icon = Icons.Outlined.Schedule,
                        text = "${DateFormatter.formatMatchDate(match.date)} , ${DateFormatter.formatMatchTime(match.startTime)} : ${DateFormatter.formatMatchTime(match.endTime)}"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Location
                    InfoRow(
                        icon = Icons.Outlined.LocationOn,
                        text = match.playground.address.ifEmpty { match.playground.name }
                    )
                }

                // Price
                Text(
                    text = "${match.currency} ${match.price}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PriceGold,
                    modifier = Modifier.align(Alignment.Bottom)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Players Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Player Avatars
                Box {
                    match.players.take(5).forEachIndexed { index, player ->
                        AsyncImage(
                            model = player.image,
                            contentDescription = null,
                            modifier = Modifier
                                .padding(start = (index * 16).dp)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.LightGray)
                                .background(Color.White, CircleShape) // Border effect
                                .padding(1.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                
                val avatarWidth = if (match.players.isNotEmpty()) (16 * (minOf(match.players.size, 5) - 1) + 24).dp else 0.dp
                Spacer(modifier = Modifier.width(if (match.players.isNotEmpty()) 12.dp + avatarWidth else 0.dp))
                
                val remainingSpots = match.playersPerSide * 2 - match.playersCount
                Text(
                    text = if (match.status.lowercase() == "completed" || match.status.lowercase() == "done") {
                        "${match.playersCount}/${match.playersPerSide * 2} Players"
                    } else {
                        "${match.playersCount} Players . $remainingSpots Spots Left"
                    },
                    fontSize = 13.sp,
                    color = TextGrey
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Buttons
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF007AFF))
                ) {
                    Text(stringResource(Res.string.match_card_view_details), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (backgroundColor, textColor, labelId) = when (status.lowercase()) {
        "completed", "done" -> Triple(Color(0xFFE8F5E9), Color(0xFF4CAF50), Res.string.status_done)
        "cancelled", "canceled" -> Triple(Color(0xFFFFEBEE), Color(0xFFF44336), Res.string.status_canceled)
        "in progress", "in_progress", "active" -> Triple(Color(0xFFFFF9C4), Color(0xFFFBC02D), Res.string.status_in_progress)
        else -> Triple(Color(0xFFE3F2FD), Color(0xFF2196F3), Res.string.home_match_public) // Default
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = stringResource(labelId),
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = Color(0xFF9E9E9E)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            color = Color(0xFF9E9E9E),
            maxLines = 1
        )
    }
}


