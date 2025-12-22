package com.example.moveup.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AuthResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: AuthDataDto? = null,
    @SerializedName("error")
    val error: Map<String, String>? = null
)

data class AuthDataDto(
    @SerializedName("user")
    val user: UserDto,
    @SerializedName("message")
    val message: String? = null, // message might be missing in login response based on example
    @SerializedName("token")
    val token: String? = null
)
