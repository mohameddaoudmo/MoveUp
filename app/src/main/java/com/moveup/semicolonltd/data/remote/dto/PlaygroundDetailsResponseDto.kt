package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PlaygroundDetailsResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: PlaygroundDto? = null,
    @SerializedName("error")
    val error: List<String>? = null
)
