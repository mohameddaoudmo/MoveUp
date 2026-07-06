package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class VerifyOtpRequestDto(
    @SerialName("email")
    val email: String,
    @SerialName("otp")
    val otp: String
)
