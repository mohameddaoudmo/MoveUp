package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class OrganizerDashboardResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String,
    @SerialName("data") val data: OrganizerDashboardDataDto? = null,
    @SerialName("pagination") val pagination: PaginationDto? = null
)

@Serializable
data class OrganizerDashboardDataDto(
    @SerialName("data") val playgrounds: List<OrganizerPlaygroundDto>,
    @SerialName("insights") val insights: OrganizerInsightsDto
)

@Serializable
data class OrganizerPlaygroundDto(
    @SerialName("playground_id") val playgroundId: Int,
    @SerialName("playground_name") val playgroundName: String,
    @SerialName("total_revenue") val totalRevenue: Double,
    @SerialName("total_fees") val totalFees: Double,
    @SerialName("total_games_hosted") val totalGamesHosted: Int
)

@Serializable
data class OrganizerInsightsDto(
    @SerialName("total_games_hosted") val totalGamesHosted: Int,
    @SerialName("total_revenue") val totalRevenue: Double
)

fun OrganizerDashboardResponseDto.toDomain(): com.moveup.semicolonltd.domain.model.OrganizerDashboard {
    return com.moveup.semicolonltd.domain.model.OrganizerDashboard(
        playgrounds = data?.playgrounds?.map { it.toDomain() } ?: emptyList(),
        insights = data?.insights?.toDomain() ?: com.moveup.semicolonltd.domain.model.OrganizerInsights(0, 0.0)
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
