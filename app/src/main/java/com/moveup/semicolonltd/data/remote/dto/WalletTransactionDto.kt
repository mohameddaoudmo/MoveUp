package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WalletTransactionDto(
    @SerializedName("id") val id: Int,
    @SerializedName("amount") val amount: String,
    @SerializedName("currency") val currency: String,
    @SerializedName("type") val type: String,
    @SerializedName("description") val description: String,
    @SerializedName("balance_after") val balanceAfter: String,
    @SerializedName("date") val date: String,
    @SerializedName("status") val status: String
)

data class PaginatedWalletResponseDto(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: WalletDataWrapperDto,
    @SerializedName("pagination") val pagination: PaginationDto
)

data class WalletDataWrapperDto(
    @SerializedName("data") val transactions: List<WalletTransactionDto>
)
