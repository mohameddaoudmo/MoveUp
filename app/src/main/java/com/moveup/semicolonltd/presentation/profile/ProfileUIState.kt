package com.moveup.semicolonltd.presentation.profile

import com.moveup.semicolonltd.domain.model.User

data class ProfileUiState(
    val isLoading: Boolean = true,
    val user: User? = null,
    val error: String? = null,
    val averageRating: String? = null,
    val reviews: List<com.moveup.semicolonltd.domain.model.Review> = emptyList(),
    val upcomingMatches: List<com.moveup.semicolonltd.domain.model.Match> = emptyList(),
    val playedMatches: List<com.moveup.semicolonltd.domain.model.Match> = emptyList(),
    val currency: String = "EGP"
)
