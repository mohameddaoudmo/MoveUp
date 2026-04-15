package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WalletTransactionDto(
    @SerializedName("id") val id: Int,
    @SerializedName("type") val type: String?,
    @SerializedName("description") val description: String?,
    @SerializedName("currency") val currency: String?,
    // API uses "credit_palyer" (typo on server side) for incoming funds
    @SerializedName("credit_palyer") val creditPlayer: String?,
    // API uses "debit_player" for outgoing funds
    @SerializedName("debit_player") val debitPlayer: String?,
    @SerializedName("debit_system") val debitSystem: String?,
    @SerializedName("credit_system") val creditSystem: String?,
    @SerializedName("fees_credit") val feesCredit: String?,
    @SerializedName("fees_debit") val feesDebit: String?,
    @SerializedName("date") val date: String?,
    @SerializedName("created_at_human") val createdAtHuman: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("stripe_payment_id") val stripePaymentId: String?
)

data class PaginatedWalletResponseDto(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: WalletDataWrapperDto,
    @SerializedName("pagination") val pagination: PaginationDto?
)

data class WalletDataWrapperDto(
    @SerializedName("data") val transactions: List<WalletTransactionDto>
)
