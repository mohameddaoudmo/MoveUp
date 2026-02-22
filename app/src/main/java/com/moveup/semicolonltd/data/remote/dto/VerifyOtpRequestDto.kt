package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class VerifyOtpRequestDto(
    @SerializedName("email")
    val email: String,
    @SerializedName("otp")
    val otp: String
)
