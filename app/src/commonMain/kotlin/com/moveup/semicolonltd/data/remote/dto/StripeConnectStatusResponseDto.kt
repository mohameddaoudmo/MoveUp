package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class StripeConnectStatusResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String?,
    @SerialName("data") val data: StripeConnectStatusDataDto
)

@Serializable
data class StripeConnectStatusDataDto(
    @SerialName("status") val status: String?,              // "active", "incomplete", etc.
    @SerialName("details_submitted") val detailsSubmitted: Boolean?,
    @SerialName("payouts_enabled") val payoutsEnabled: Boolean?,
    @SerialName("charges_enabled") val chargesEnabled: Boolean?,
    @SerialName("disabled_reason") val disabledReason: String?,
    @SerialName("requirements") val requirements: List<String>?
)
