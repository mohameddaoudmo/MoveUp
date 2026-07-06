package com.moveup.semicolonltd.data.remote.dto

@Serializable
data class AverageRatingResponseDto(
    val status: Int,
    val message: String,
    val data: String
)
