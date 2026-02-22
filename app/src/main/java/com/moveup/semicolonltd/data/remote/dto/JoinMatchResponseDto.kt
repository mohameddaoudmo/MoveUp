package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class JoinMatchResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: MatchDto
)
