package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SettingsResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: SettingsDataDto
)

data class SettingsDataDto(
    @SerializedName("data")
    val data: List<SettingItemDto>
)

data class SettingItemDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("key")
    val key: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("value")
    val value: Any?, // Can be String or Int or Double
    @SerializedName("image")
    val image: String?
)
