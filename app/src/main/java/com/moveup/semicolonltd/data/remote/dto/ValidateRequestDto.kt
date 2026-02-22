package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ValidateRequestDto(
    @SerializedName("phone")
    val phone: String? = null,
    @SerializedName("email")
    val email: String? = null,
    @SerializedName("NickName")
    val nickName: String? = null
)
