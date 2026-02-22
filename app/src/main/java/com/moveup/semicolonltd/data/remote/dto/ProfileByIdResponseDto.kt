package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProfileByIdResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: UserDto
)

data class AverageRatingByIdResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: String
)
