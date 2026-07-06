package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class LoginRequestDto(
    @SerialName("email")
    val email: String,
    @SerialName("password")
    val password: String,
    @SerialName("device_token")
    val deviceToken: String? = null,
    @SerialName("platform")
    val platform: String = "android",
    @SerialName("uuid")
    val uuid: String? = null
)
