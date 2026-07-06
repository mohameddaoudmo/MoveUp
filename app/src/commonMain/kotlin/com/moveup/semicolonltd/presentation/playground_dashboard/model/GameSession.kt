package com.moveup.semicolonltd.presentation.playground_dashboard.model

import androidx.compose.ui.graphics.Color

enum class GameStatus(val label: String, val color: Color, val containerColor: Color) {
    Upcoming("Upcoming", Color(0xFF007AFF), Color(0xFFE5F1FF)),
    Pending("Pending", Color(0xFFF2994A), Color(0xFFFFF4E5)),
    Cancelled("Cancelled", Color(0xFFFF3B30), Color(0xFFFFE5E5))
}

data class GameSession(
    val title: String,
    val date: String,
    val time: String,
    val type: String,
    val location: String,
    val price: String,
    val status: GameStatus
)
