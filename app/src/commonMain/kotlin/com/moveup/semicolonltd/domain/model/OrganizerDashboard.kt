package com.moveup.semicolonltd.domain.model

data class OrganizerDashboard(
    val playgrounds: List<OrganizerPlayground>,
    val insights: OrganizerInsights
)

data class OrganizerPlayground(
    val id: Int,
    val name: String,
    val revenue: Double,
    val fees: Double,
    val gamesHosted: Int
)

data class OrganizerInsights(
    val totalGamesHosted: Int,
    val totalRevenue: Double
)
