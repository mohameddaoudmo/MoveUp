package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class StripeConnectStatusResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String? = null,
    @SerialName("data") val data: StripeConnectStatusDataDto? = null
)

@Serializable
data class StripeConnectStatusDataDto(
    @SerialName("status") val status: String? = null,              // "active", "incomplete", etc.
    @SerialName("details_submitted") val detailsSubmitted: Boolean? = null,
    @SerialName("payouts_enabled") val payoutsEnabled: Boolean? = null,
    @SerialName("charges_enabled") val chargesEnabled: Boolean? = null,
    @SerialName("disabled_reason") val disabledReason: String? = null,
    @SerialName("requirements") val requirements: List<String>? = null
)
