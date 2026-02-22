package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ForgetPasswordRequestDto(
    @SerializedName("email")
    val email: String
)
