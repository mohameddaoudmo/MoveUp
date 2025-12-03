package com.example.moveup.presentation.sport_selection

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. Data Model for a Sport Option
data class SportOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String // Using Emoji for demo, replace with R.drawable.image_id
)

@Composable
fun PickSportScreen(
    onBackClick: () -> Unit,
    onNavigateNext: (String) -> Unit
) {
    // 2. State: Tracks which sport is currently selected
    // Defaulting to "Football" (index 0) to match screenshot
    var selectedSportId by remember { mutableStateOf("football") }

    val sports = listOf(
        SportOption("football", "Football", "The world's most popular team sport", "⚽"),
        SportOption("basketball", "Basketball", "Fast-paced teamwork and scoring", "🏀"),
        SportOption("tennis", "Tennis", "Precision, speed, and one-on-one competition", "🎾")
    )

    // Colors from screenshot
    val primaryBlue = Color(0xFF007AFF)
    val backgroundWhite = Color(0xFFF9F9F9)

    Scaffold(
        containerColor = backgroundWhite,
        topBar = {
            // Simple Back Icon
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.padding(top = 16.dp, start = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.Black,
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        bottomBar = {
            // Sticky Bottom Button
            Button(
                onClick = { onNavigateNext(selectedSportId) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .height(56.dp)
            ) {
                Text(
                    text = "Get Started",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
        ) {
            
            // Header Text
            Text(
                text = "Pick Your Sport to\nContinue",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black,
                lineHeight = 36.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            )

            // Info Banner (Gray Box)
            InfoBanner()

            Spacer(modifier = Modifier.height(24.dp))

            // Sport List
            sports.forEach { sport ->
                SportItemCard(
                    sport = sport,
                    isSelected = selectedSportId == sport.id,
                    onSelect = { selectedSportId = sport.id }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun InfoBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF0F0F0)) // Light Gray
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Target Icon (Using Emoji for demo)
        Text(text = "🎯", fontSize = 32.sp)
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = "Tell us what sport you play to customize your experience.",
            fontSize = 14.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium,
            lineHeight = 20.sp
        )
    }
}

@Composable
fun SportItemCard(
    sport: SportOption,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    // Colors
    val selectedYellow = Color(0xFFF5C518) // Mustard/Gold Yellow
    val unselectedWhite = Color.White
    val selectedBorder = Color(0xFF007AFF) // Blue border
    val unselectedBorder = Color.LightGray.copy(alpha = 0.5f)

    // Animation for smooth color change
    val backgroundColor by animateColorAsState(targetValue = if (isSelected) selectedYellow else unselectedWhite, label = "bg")
    val borderColor by animateColorAsState(targetValue = if (isSelected) selectedBorder else unselectedBorder, label = "border")
    
    // Text Color logic: In screenshot, selected item has white text, unselected has black
    val titleColor = if (isSelected) Color.White else Color.Black
    val subtitleColor = if (isSelected) Color.White.copy(alpha = 0.9f) else Color.Black

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onSelect() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sport Icon / Image
        // In a real app: Image(painter = painterResource(id = R.drawable.football), ...)
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(text = sport.emoji, fontSize = 40.sp)
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Text Content
        Column(
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = sport.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = titleColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = sport.subtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = subtitleColor,
                lineHeight = 18.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PickSportPreview() {
    PickSportScreen(onBackClick = {}, onNavigateNext = {})
}
