package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class OrganizerDashboardResponseDto(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: OrganizerDashboardDataDto,
    @SerializedName("pagination") val pagination: PaginationDto
)

data class OrganizerDashboardDataDto(
    @SerializedName("data") val playgrounds: List<OrganizerPlaygroundDto>,
    @SerializedName("insights") val insights: OrganizerInsightsDto
)

data class OrganizerPlaygroundDto(
    @SerializedName("playground_id") val playgroundId: Int,
    @SerializedName("playground_name") val playgroundName: String,
    @SerializedName("total_revenue") val totalRevenue: Double,
    @SerializedName("total_fees") val totalFees: Double,
    @SerializedName("total_games_hosted") val totalGamesHosted: Int
)

data class OrganizerInsightsDto(
    @SerializedName("total_games_hosted") val totalGamesHosted: Int,
    @SerializedName("total_revenue") val totalRevenue: Double
)

fun OrganizerDashboardResponseDto.toDomain(): com.moveup.semicolonltd.domain.model.OrganizerDashboard {
    return com.moveup.semicolonltd.domain.model.OrganizerDashboard(
        playgrounds = data.playgrounds.map { it.toDomain() },
        insights = data.insights.toDomain()
    )
}

fun OrganizerPlaygroundDto.toDomain(): com.moveup.semicolonltd.domain.model.OrganizerPlayground {
    return com.moveup.semicolonltd.domain.model.OrganizerPlayground(
        id = playgroundId,
        name = playgroundName,
        revenue = totalRevenue,
        fees = totalFees,
        gamesHosted = totalGamesHosted
    )
}

fun OrganizerInsightsDto.toDomain(): com.moveup.semicolonltd.domain.model.OrganizerInsights {
    return com.moveup.semicolonltd.domain.model.OrganizerInsights(
        totalGamesHosted = totalGamesHosted,
        totalRevenue = totalRevenue
    )
}
