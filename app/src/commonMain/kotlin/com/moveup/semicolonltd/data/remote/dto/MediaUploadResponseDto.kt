package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class MediaUploadResponseDto(
    @SerialName("status") val status: Int,
    @SerialName("message") val message: String,
    @SerialName("data") val data: MediaUploadDataDto
)

@Serializable
data class MediaUploadDataDto(
    @SerialName("url") val url: String,
    @SerialName("type") val type: String,
    @SerialName("collection") val collection: String,
    @SerialName("temp_path") val tempPath: String
)
