package com.moveup.semicolonltd.domain.model

data class PlaygroundSpecificDashboard(
    val matches: List<Match>,
    val insights: PlaygroundSpecificInsights
)

data class PlaygroundSpecificInsights(
    val totalGamesHosted: Int,
    val totalRevenue: Double,
    val chartData: List<ChartData>
)

data class ChartData(
    val month: String,
    val gamesHosted: Int,
    val totalRevenue: Double
)
