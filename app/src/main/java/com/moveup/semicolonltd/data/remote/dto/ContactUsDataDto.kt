package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ContactUsDataDto(
    val id: Int,
    val name: String,
    val email: String,
    val message: String,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)
