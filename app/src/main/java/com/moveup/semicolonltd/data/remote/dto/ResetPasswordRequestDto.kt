package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ResetPasswordRequestDto(
    @SerializedName("email")
    val email: String,
    @SerializedName("otp")
    val otp: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("password_confirmation")
    val passwordConfirmation: String
)
