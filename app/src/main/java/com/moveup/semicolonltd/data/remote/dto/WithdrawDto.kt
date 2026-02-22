package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WithdrawRequestDto(
    @SerializedName("amount")
    val amount: String
)

data class WithdrawResponseDto(
    @SerializedName("status")
    val status: String, // "success" or "error" in current API, but let's check if it's int or string.
    // Wait, the user provided example shows "status": "success".
    // Yet other DTOs (PaymentSheetResponseDto) use Int for status.
    // The user sample: "status": "success".
    // I should check if I can support both or if I should stick to String based on the user provided JSON.
    // User JSON: { "status": "success", "message": "...", "data": { ... } }
    // Let's assume String for now based on the prompt.
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: WithdrawDataDto?
)

data class WithdrawDataDto(
    @SerializedName("status")
    val status: String,
    @SerializedName("refunded_ids")
    val refundedIds: List<String>,
    @SerializedName("amount_refunded")
    val amountRefunded: Double
)
