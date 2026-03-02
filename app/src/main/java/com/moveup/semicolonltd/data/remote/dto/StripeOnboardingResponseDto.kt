package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StripeOnboardingResponseDto(
    @SerializedName("status") val status: String,
    @SerializedName("url") val url: String?,
    @SerializedName("message") val message: String?
)
