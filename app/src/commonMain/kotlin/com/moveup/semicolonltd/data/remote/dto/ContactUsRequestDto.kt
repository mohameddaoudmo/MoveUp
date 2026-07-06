package com.moveup.semicolonltd.data.remote.dto

@Serializable
data class ContactUsRequestDto(
    val name: String,
    val email: String,
    val message: String
)
