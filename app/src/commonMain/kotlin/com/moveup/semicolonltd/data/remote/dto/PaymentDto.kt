package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

/**
 * Request DTO for initiating payment
 */
@Serializable
data class PaymentRequestDto(
    @SerialName("amount")
    val amount: String
)

/**
 * Response DTO from /payment-sheet endpoint
 */
@Serializable
data class PaymentSheetResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String,
    @SerialName("data") val data: PaymentSheetDataDto
)

@Serializable
data class PaymentSheetDataDto(
    @SerialName("paymentIntent")
    val paymentIntent: String,
    
    @SerialName("ephemeralKey")
    val ephemeralKey: String? = null,
    
    @SerialName("customer")
    val customer: String? = null,
    
    @SerialName("publishableKey")
    val publishableKey: String
)
