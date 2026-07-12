package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class StripeOnboardingResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String? = null,
    @SerialName("data") val data: StripeOnboardingDataDto? = null
)

@Serializable
data class StripeOnboardingDataDto(
    @SerialName("url") val url: String
)
