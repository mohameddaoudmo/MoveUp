package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ConnectBalanceResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String,
    @SerialName("data") val data: ConnectBalanceDataDto? = null
)

@Serializable
data class ConnectBalanceDataDto(
    @SerialName("available") val available: List<BalanceItemDto>,
    @SerialName("pending") val pending: List<BalanceItemDto>
)

@Serializable
data class BalanceItemDto(
    @SerialName("amount") val amount: Double,
    @SerialName("currency") val currency: String
)
