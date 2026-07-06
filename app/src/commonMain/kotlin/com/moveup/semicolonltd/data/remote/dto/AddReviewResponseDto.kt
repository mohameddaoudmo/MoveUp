package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class AddReviewResponseDto(
    val status: Int,
    val message: String,
    val data: UserReviewDto 
)
