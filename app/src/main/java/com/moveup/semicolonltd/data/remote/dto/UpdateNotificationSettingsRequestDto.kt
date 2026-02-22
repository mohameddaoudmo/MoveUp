package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UpdateNotificationSettingsRequestDto(
    @SerializedName("key")
    val key: String = "Toggle",
    @SerializedName("value")
    val value: Boolean
)
