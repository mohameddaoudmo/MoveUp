package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AddReviewRequestDto(
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("comment")
    val comment: String,
    @SerializedName("rating")
    val rating: String?,
    @SerializedName("reviewable_id")
    val reviewableId: Int,
    @SerializedName("reviewable_type")
    val reviewableType: String
)
