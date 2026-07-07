package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ContactUsResponseDto(
    val status: Int,
    val message: String,
    val data: ContactUsDataDto
)
