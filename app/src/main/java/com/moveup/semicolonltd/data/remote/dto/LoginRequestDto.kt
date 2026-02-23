package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequestDto(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("device_token")
    val deviceToken: String? = null,
    @SerializedName("platform")
    val platform: String = "android",
    @SerializedName("uuid")
    val uuid: String? = null
)
