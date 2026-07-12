package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

import kotlinx.serialization.json.JsonElement

@Serializable
data class SettingsResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: SettingsDataDto
)

@Serializable
data class SettingsDataDto(
    @SerialName("data")
    val data: List<SettingItemDto>
)

@Serializable
data class SettingItemDto(
    @SerialName("id")
    val id: Int,
    @SerialName("key")
    val key: String,
    @SerialName("type")
    val type: String,
    @SerialName("value")
    val value: JsonElement? = null, // Can be String or Int or Double
    @SerialName("image")
    val image: String? = null
)
