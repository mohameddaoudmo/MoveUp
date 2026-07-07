package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AverageRatingResponseDto(
    val status: Int,
    val message: String,
    val data: String
)
