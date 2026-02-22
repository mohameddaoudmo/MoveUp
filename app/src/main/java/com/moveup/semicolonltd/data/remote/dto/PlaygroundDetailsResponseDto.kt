package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PlaygroundDetailsResponseDto(
    val status: Int,
    val message: String,
    val data: PlaygroundDto
)
