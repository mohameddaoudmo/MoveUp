package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class WalletBalanceResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String,
    @SerialName("data") val data: WalletBalanceDataDto? = null
)

@Serializable
data class WalletBalanceDataDto(
    @SerialName("balance") val balance: Double,
    @SerialName("currency") val currency: String
)
