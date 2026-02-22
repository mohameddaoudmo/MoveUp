package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class JoinMatchRequestDto(
    @SerializedName("match_id")
    val matchId: Int,
    @SerializedName("team_side")
    val teamSide: String
)
