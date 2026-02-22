package com.moveup.semicolonltd.domain.model

data class HomeData(
    val userProfile: User? = null,
    val nearbyMatches: List<Match>? = null,
    val nearbyPlaygrounds: List<Playground>? = null,
    val upcomingMatch: Match? = null,
    val currency: String? = null
)
