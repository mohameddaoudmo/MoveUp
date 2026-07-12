package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class AddReviewRequestDto(
    @SerialName("user_id")
    val userId: Int,
    @SerialName("comment")
    val comment: String,
    @SerialName("rating")
    val rating: String? = null,
    @SerialName("reviewable_id")
    val reviewableId: Int,
    @SerialName("reviewable_type")
    val reviewableType: String
)
