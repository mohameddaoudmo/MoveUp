package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ValidateResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: Any? = null,
    @SerializedName("error")
    val error: Map<String, Any>? = null
)
