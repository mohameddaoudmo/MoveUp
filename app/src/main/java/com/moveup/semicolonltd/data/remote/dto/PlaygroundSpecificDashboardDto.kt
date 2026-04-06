package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.moveup.semicolonltd.domain.model.ChartData
import com.moveup.semicolonltd.domain.model.PlaygroundSpecificDashboard
import com.moveup.semicolonltd.domain.model.PlaygroundSpecificInsights

data class PlaygroundSpecificDashboardResponseDto(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: PlaygroundSpecificDashboardDataDto,
    @SerializedName("pagination") val pagination: PaginationDto?
)

data class PlaygroundSpecificDashboardDataDto(
    @SerializedName("data") val matches: List<MatchDto>,
    @SerializedName("insights") val insights: PlaygroundSpecificInsightsDto
)

data class PlaygroundSpecificInsightsDto(
    @SerializedName("total_games_hosted") val totalGamesHosted: Int,
    @SerializedName("total_revenue") val totalRevenue: Double,
    @SerializedName("chart_data") val chartData: List<ChartDataDto>
)

data class ChartDataDto(
    @SerializedName("month") val month: String,
    @SerializedName("games_hosted") val gamesHosted: Int,
    @SerializedName("total_revenue") val totalRevenue: Double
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
