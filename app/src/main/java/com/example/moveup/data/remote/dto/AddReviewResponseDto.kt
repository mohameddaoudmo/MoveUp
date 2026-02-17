package com.example.moveup.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AddReviewResponseDto(
    val status: Int,
    val message: String,
    val data: UserReviewDto 
)
