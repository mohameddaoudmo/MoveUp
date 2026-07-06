package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class WalletTransactionDto(
    @SerialName("id") val id: Int,
    @SerialName("type") val type: String?,
    @SerialName("description") val description: String?,
    @SerialName("currency") val currency: String?,
    // API uses "credit_palyer" (typo on server side) for incoming funds
    @SerialName("credit_palyer") val creditPlayer: String?,
    // API uses "debit_player" for outgoing funds
    @SerialName("debit_player") val debitPlayer: String?,
    @SerialName("debit_system") val debitSystem: String?,
    @SerialName("credit_system") val creditSystem: String?,
    @SerialName("fees_credit") val feesCredit: String?,
    @SerialName("fees_debit") val feesDebit: String?,
    @SerialName("date") val date: String?,
    @SerialName("created_at_human") val createdAtHuman: String?,
    @SerialName("status") val status: String?,
    @SerialName("stripe_payment_id") val stripePaymentId: String?
)

@Serializable
data class PaginatedWalletResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String,
    @SerialName("data") val data: WalletDataWrapperDto,
    @SerialName("pagination") val pagination: PaginationDto?
)

@Serializable
data class WalletDataWrapperDto(
    @SerialName("data") val transactions: List<WalletTransactionDto>
)
