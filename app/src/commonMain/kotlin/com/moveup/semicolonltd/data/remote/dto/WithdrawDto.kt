package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class WithdrawRequestDto(
    @SerialName("amount")
    val amount: String
)

@Serializable
data class WithdrawResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: WithdrawDataDto? = null
)

@Serializable
data class WithdrawDataDto(
    @SerialName("status")
    val status: String,
    @SerialName("refunded_ids")
    val refundedIds: List<String>,
    @SerialName("amount_refunded")
    val amountRefunded: Double,
    @SerialName("debit_system")
    val debitSystem: String? = null
)
