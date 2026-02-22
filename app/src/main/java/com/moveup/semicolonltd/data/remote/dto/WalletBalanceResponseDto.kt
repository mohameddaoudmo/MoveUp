package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WalletBalanceResponseDto(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: WalletBalanceDataDto
)

data class WalletBalanceDataDto(
    @SerializedName("balance") val balance: String,
    @SerializedName("currency") val currency: String
)
