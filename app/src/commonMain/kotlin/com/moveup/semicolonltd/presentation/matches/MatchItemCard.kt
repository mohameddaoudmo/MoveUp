package com.moveup.semicolonltd.presentation.matches

import androidx.compose.foundation.BorderStroke
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.Organizer
import com.moveup.semicolonltd.domain.model.Playground

@Composable
fun MatchItemCard(
    match: Match,
    onClick: () -> Unit
) {
    // Colors based on the image/design
    val priceColor = Color(0xFFFFC107) // Gold/Yellow
    val textColor = Color.Gray
    val titleColor = Color.Black
    val borderColor = Color(0xFFE0E0E0) // Light Grey for button border

    val formattedDate = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchDate(match.date)
    val startTime = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchTime(match.startTime)
    val endTime = com.moveup.semicolonltd.presentation.common.DateFormatter.formatMatchTime(match.endTime)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            // 1. Title and Price Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                
                Text(
                    text = "${match.currency} ${match.price}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = priceColor
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Date and Time
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = stringResource(Res.string.content_desc_time),
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$formattedDate  $startTime - $endTime",
                    fontSize = 14.sp,
                    color = textColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Organizer / Info
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = stringResource(Res.string.content_desc_user),
                    tint = textColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${stringResource(Res.string.format_players_side, match.playersPerSide)}  @${match.organizer.firstName} ${match.organizer.lastName}",
                    fontSize = 14.sp,
                    color = textColor,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Action Button
            OutlinedButton(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, borderColor),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = titleColor
                )
            ) {
                Text(
                    text = stringResource(Res.string.match_card_view_details),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

