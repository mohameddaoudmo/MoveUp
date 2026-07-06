package com.moveup.semicolonltd.presentation.notifications

import androidx.compose.foundation.background
import com.moveup.semicolonltd.generated.resources.*
import org.jetbrains.compose.resources.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import com.moveup.semicolonltd.domain.model.Notification
import org.jetbrains.compose.resources.stringResource

@Composable
fun NotificationsScreen(
    viewModel: NotificationViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    onNotificationClick: (Notification) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val listState = rememberLazyListState()

    // Pagination check
    val isAtBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            
            if (totalItems == 0) return@derivedStateOf false
            
            val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            
            lastVisibleItemIndex >= totalItems - 2 // Trigger before reaching exactly the end
        }
    }

    LaunchedEffect(isAtBottom) {
        if (isAtBottom) {
            viewModel.loadNotifications()
        }
    }

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = {
            NotificationTopBar(onBackClick = onBackClick)
        },
        containerColor = Color.White
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (val currentState = state) {
                is NotificationState.Loading -> {
                     Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                         CircularProgressIndicator(color = Color(0xFF007AFF))
                     }
                }
                is NotificationState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = currentState.message, color = Color.Red)
                    }
                }
                is NotificationState.Success -> {
                    if (currentState.notifications.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = stringResource(Res.string.no_notifications_yet), color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(currentState.notifications) { notification ->
                                NotificationRow(
                                    notification = notification,
                                    onClick = { onNotificationClick(notification) }
                                )
                                Divider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    thickness = 0.5.dp,
                                    color = Color.LightGray.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationTopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBackClick) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.action_back), modifier = Modifier.size(20.dp), tint = Color.Black)
        }
        
        Text(
            text = stringResource(Res.string.title_notifications),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp),
            color = Color.Black
        )
        
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun NotificationRow(
    notification: Notification,
    onClick: () -> Unit
) {
    val icon = getNotificationIcon(notification.type)
    val iconBgColor = getNotificationColor(notification.type)

    Row(
        modifier = Modifier
            .fillMaxWidth() 
            .clickable { onClick() }
            .background(if (!notification.isRead) Color(0xFFF0F8FF) else Color.White) // Highlight unread
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Icon Section
        Box(modifier = Modifier.size(48.dp)) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(iconBgColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconBgColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            if (!notification.isRead) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(Color.Red, CircleShape)
                        .align(Alignment.TopEnd)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Text Section
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(4.dp))

            // Display message only if not null
            notification.message?.let { msg ->
                Text(
                    text = msg,
                    fontSize = 13.sp,
                    color = Color.DarkGray,
                    lineHeight = 18.sp
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = notification.createdAt,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

fun getNotificationIcon(type: String): ImageVector {
    return when (type) {
        "match_notification" -> Icons.Default.SportsSoccer
        "post_match_review" -> Icons.Default.Star
        "new_playground_nearby" -> Icons.Default.LocationOn
        "new_match_nearby" -> Icons.Default.LocationOn
        "matches_missing_players" -> Icons.Default.Group
        "new_comment" -> Icons.Default.Comment
        "player_joined_match" -> Icons.Default.PersonAdd
        else -> Icons.Outlined.Notifications
    }
}

fun getNotificationColor(type: String): Color {
    return when (type) {
        "match_notification" -> Color(0xFF007AFF) // Blue
        "post_match_review" -> Color(0xFFFFCC00) // Yellow
        "new_playground_nearby" -> Color(0xFF4CD964) // Green
        "new_match_nearby" -> Color(0xFF4CD964) // Green
        "matches_missing_players" -> Color(0xFFFF3B30) // Red
        "new_comment" -> Color(0xFFFF9500) // Orange
        "player_joined_match" -> Color(0xFF5856D6) // Purple
        else -> Color.Gray
    }
}

