package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class WalletTransactionDto(
    @SerialName("id") val id: Int,
    @SerialName("type") val type: String? = null,
    @SerialName("description") val description: String? = null,
    @SerialName("currency") val currency: String? = null,
    // API uses "credit_palyer" (typo on server side) for incoming funds
    @SerialName("credit_palyer") val creditPlayer: String? = null,
    // API uses "debit_player" for outgoing funds
    @SerialName("debit_player") val debitPlayer: String? = null,
    @SerialName("debit_system") val debitSystem: String? = null,
    @SerialName("credit_system") val creditSystem: String? = null,
    @SerialName("fees_credit") val feesCredit: String? = null,
    @SerialName("fees_debit") val feesDebit: String? = null,
    @SerialName("date") val date: String? = null,
    @SerialName("created_at_human") val createdAtHuman: String? = null,
    @SerialName("status") val status: String? = null,
    @SerialName("stripe_payment_id") val stripePaymentId: String? = null
)

@Serializable
data class PaginatedWalletResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String,
    @SerialName("data") val data: WalletDataWrapperDto? = null,
    @SerialName("pagination") val pagination: PaginationDto? = null
)

@Serializable
data class WalletDataWrapperDto(
    @SerialName("data") val transactions: List<WalletTransactionDto>
)
