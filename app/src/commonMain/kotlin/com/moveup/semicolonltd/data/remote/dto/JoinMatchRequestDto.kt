package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class JoinMatchRequestDto(
    @SerialName("match_id")
    val matchId: Int,
    @SerialName("team_side")
    val teamSide: String
)
