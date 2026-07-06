package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ForgetPasswordRequestDto(
    @SerialName("email")
    val email: String
)
