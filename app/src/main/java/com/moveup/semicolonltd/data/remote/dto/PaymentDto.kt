package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Request DTO for initiating payment
 */
data class PaymentRequestDto(
    @SerializedName("amount")
    val amount: String
)

/**
 * Response DTO from /payment-sheet endpoint
 */
data class PaymentSheetResponseDto(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: PaymentSheetDataDto
)

data class PaymentSheetDataDto(
    @SerializedName("paymentIntent")
    val paymentIntent: String,
    
    @SerializedName("ephemeralKey")
    val ephemeralKey: String?,
    
    @SerializedName("customer")
    val customer: String?,
    
    @SerializedName("publishableKey")
    val publishableKey: String
)
