package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ConnectBalanceResponseDto(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: ConnectBalanceDataDto
)

data class ConnectBalanceDataDto(
    @SerializedName("available") val available: List<BalanceItemDto>,
    @SerializedName("pending") val pending: List<BalanceItemDto>
)

data class BalanceItemDto(
    @SerializedName("amount") val amount: Double,
    @SerializedName("currency") val currency: String
)
