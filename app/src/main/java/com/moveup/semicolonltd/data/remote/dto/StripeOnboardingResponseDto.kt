package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StripeOnboardingResponseDto(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: StripeOnboardingDataDto?
)

data class StripeOnboardingDataDto(
    @SerializedName("url") val url: String
)
