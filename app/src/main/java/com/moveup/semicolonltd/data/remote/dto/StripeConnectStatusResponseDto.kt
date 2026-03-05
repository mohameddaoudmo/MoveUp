package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StripeConnectStatusResponseDto(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String?,
    @SerializedName("data") val data: StripeConnectStatusDataDto
)

data class StripeConnectStatusDataDto(
    @SerializedName("status") val status: String?,              // "active", "incomplete", etc.
    @SerializedName("details_submitted") val detailsSubmitted: Boolean?,
    @SerializedName("payouts_enabled") val payoutsEnabled: Boolean?,
    @SerializedName("charges_enabled") val chargesEnabled: Boolean?,
    @SerializedName("disabled_reason") val disabledReason: String?,
    @SerializedName("requirements") val requirements: List<String>?
)
