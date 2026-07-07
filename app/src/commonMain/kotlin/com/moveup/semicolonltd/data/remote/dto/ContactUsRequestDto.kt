package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ContactUsRequestDto(
    val name: String,
    val email: String,
    val message: String
)
