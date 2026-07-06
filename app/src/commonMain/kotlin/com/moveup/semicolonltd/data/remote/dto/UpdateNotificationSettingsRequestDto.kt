package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class UpdateNotificationSettingsRequestDto(
    @SerialName("key")
    val key: String = "Toggle",
    @SerialName("value")
    val value: Boolean
)
