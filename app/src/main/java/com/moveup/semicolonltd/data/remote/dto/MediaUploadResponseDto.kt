package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MediaUploadResponseDto(
    @SerializedName("status") val status: Int,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: MediaUploadDataDto
)

data class MediaUploadDataDto(
    @SerializedName("url") val url: String,
    @SerializedName("type") val type: String,
    @SerializedName("collection") val collection: String,
    @SerializedName("temp_path") val tempPath: String
)
