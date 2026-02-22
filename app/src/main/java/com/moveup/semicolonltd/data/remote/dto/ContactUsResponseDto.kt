package com.moveup.semicolonltd.data.remote.dto

data class ContactUsResponseDto(
    val status: Int,
    val message: String,
    val data: ContactUsDataDto
)
