package com.example.moveup.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ForgetPasswordRequestDto(
    @SerializedName("email")
    val email: String
)
