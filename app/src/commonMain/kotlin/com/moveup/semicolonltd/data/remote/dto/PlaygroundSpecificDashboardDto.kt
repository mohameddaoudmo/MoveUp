package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import com.moveup.semicolonltd.domain.model.ChartData
import com.moveup.semicolonltd.domain.model.PlaygroundSpecificDashboard
import com.moveup.semicolonltd.domain.model.PlaygroundSpecificInsights

@Serializable
data class PlaygroundSpecificDashboardResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String,
    @SerialName("data") val data: PlaygroundSpecificDashboardDataDto,
    @SerialName("pagination") val pagination: PaginationDto? = null
)

@Serializable
data class PlaygroundSpecificDashboardDataDto(
    @SerialName("data") val matches: List<MatchDto>,
    @SerialName("insights") val insights: PlaygroundSpecificInsightsDto
)

@Serializable
data class PlaygroundSpecificInsightsDto(
    @SerialName("total_games_hosted") val totalGamesHosted: Int,
    @SerialName("total_revenue") val totalRevenue: Double,
    @SerialName("chart_data") val chartData: List<ChartDataDto>
)

@Serializable
data class ChartDataDto(
    @SerialName("month") val month: String,
    @SerialName("games_hosted") val gamesHosted: Int,
    @SerialName("total_revenue") val totalRevenue: Double
)

fun PlaygroundSpecificDashboardResponseDto.toDomain(): PlaygroundSpecificDashboard {
    return PlaygroundSpecificDashboard(
        matches = data.matches.map { it.toDomain() },
        insights = data.insights.toDomain()
    )
}

fun PlaygroundSpecificInsightsDto.toDomain(): PlaygroundSpecificInsights {
    return PlaygroundSpecificInsights(
        totalGamesHosted = totalGamesHosted,
        totalRevenue = totalRevenue,
        chartData = chartData.map { it.toDomain() }
    )
}

fun ChartDataDto.toDomain(): ChartData {
    return ChartData(
        month = month,
        gamesHosted = gamesHosted,
        totalRevenue = totalRevenue
    )
}
