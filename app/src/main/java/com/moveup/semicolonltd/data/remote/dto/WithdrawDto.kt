package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WithdrawRequestDto(
    @SerializedName("amount")
    val amount: String
)

data class WithdrawResponseDto(
    @SerializedName("status")
    val status: Int,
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
    val amountRefunded: Double,
    @SerializedName("debit_system")
    val debitSystem: String? = null
)
