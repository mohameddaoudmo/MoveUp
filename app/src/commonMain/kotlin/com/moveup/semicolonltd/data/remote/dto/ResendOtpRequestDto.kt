package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ResendOtpRequestDto(
    val email: String
)
