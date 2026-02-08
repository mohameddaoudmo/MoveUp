package com.example.moveup.presentation.profile

import com.example.moveup.domain.model.User

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val averageRating: String? = null,
    val reviews: List<com.example.moveup.domain.model.Review> = emptyList(),
    val upcomingMatches: List<com.example.moveup.domain.model.Match> = emptyList(),
    val playedMatches: List<com.example.moveup.domain.model.Match> = emptyList(),
    val currency: String = "EGP"
)
