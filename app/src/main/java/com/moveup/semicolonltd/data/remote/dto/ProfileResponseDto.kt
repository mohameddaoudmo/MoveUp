package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ProfileResponseDto(
    val status: Int,
    val message: String,
    val data: ProfileData?,
    val error: Map<String, String>? = null
)

data class ProfileData(
    val user: UserDto
)

data class UserProfileDto(
    val id: Int,
    @SerializedName("FirstName") val firstName: String,
    @SerializedName("LastName") val lastName: String,
    val email: String,
    val phone: String,
    val image: String?, // Can be null or URL
    // Adding other fields from JSON just in case, though image is priority
    @SerializedName("self_Ranking") val selfRanking: String?,
    val balance: String?,
    val currency: String?,
    val latitude: String?,
    val longitude: String?
)
