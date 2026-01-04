package com.example.moveup.presentation.notifications

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class NotificationItem(
    val id: Int,
    val message: String,
    val timestamp: String,
    val isUnread: Boolean,
    val imageUrl: String = "" // You would use a real URL or resource here
)

@Composable
fun NotificationsScreen() {
    // Mock Data
    val notifications = listOf(
        NotificationItem(1, "Your spot in the match has been successfully confirmed", "Last Wednesday at 9:42 AM", true),
        NotificationItem(2, "Unfortunately, this match has been cancelled by the organizer", "Last Wednesday at 9:42 AM", true),
        NotificationItem(3, "A new match has been booked on your playground", "Last Wednesday at 9:42 AM", true),
        NotificationItem(4, "You’ve received a new payment for a hosted match", "Last Wednesday at 9:42 AM", true),
        NotificationItem(5, "A new player has left a review on your playground", "Last Wednesday at 9:42 AM", true),
        NotificationItem(6, "Your playground is under review. This may take up to 24 hours.", "Last Wednesday at 9:42 AM", true),
        NotificationItem(7, "The match time has been updated. Check the new schedule.", "Last Wednesday at 9:42 AM", true),
    )

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = {
            NotificationTopBar()
        },
        containerColor = Color.White
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            items(notifications) { notification ->
                NotificationRow(notification)
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color = Color.LightGray.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
fun NotificationTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { /* Handle back */ }) {
            Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", modifier = Modifier.size(20.dp))
        }
        
        Text(
            text = "Notifications",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp)
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        IconButton(onClick = { /* Handle settings */ }) {
            Icon(Icons.Outlined.Settings, contentDescription = "Settings", modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
fun NotificationRow(notification: NotificationItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Avatar Section with Unread Dot
        Box(modifier = Modifier.size(56.dp)) {
            // Main Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(Color.LightGray)
            ) {
                // Replace with actual AsyncImage (e.g., Coil)
                Image(
                    painter = painterResource(id = android.R.drawable.ic_menu_gallery),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Blue Indicator Dot
            if (notification.isUnread) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(Color(0xFF007AFF), CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                        .align(Alignment.TopStart)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Text Section
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.message,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 20.sp,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = notification.timestamp,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}
