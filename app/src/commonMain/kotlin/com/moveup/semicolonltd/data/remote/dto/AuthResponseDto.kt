package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class AuthResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: AuthDataDto? = null,
    @SerialName("error")
    val error: Map<String, Any>? = null
)

@Serializable
data class AuthDataDto(
    @SerialName("user")
    val user: UserDto,
    @SerialName("message")
    val message: String? = null, // message might be missing in login response based on example
    @SerialName("token")
    val token: String? = null
)
