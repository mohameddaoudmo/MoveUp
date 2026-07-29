package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ProfileResponseDto(
    val status: Int,
    val message: String,
    val data: ProfileData? = null,
    val error: Map<String, String>? = null
)

@Serializable
data class ProfileData(
    val user: UserDto? = null
)

@Serializable
data class UserProfileDto(
    val id: Int,
    @SerialName("FirstName") val firstName: String,
    @SerialName("LastName") val lastName: String,
    val email: String,
    val phone: String,
    val image: String? = null, // Can be null or URL
    // Adding other fields from JSON just in case, though image is priority
    @SerialName("self_Ranking") val selfRanking: String? = null,
    val balance: String? = null,
    val currency: String? = null,
    val latitude: String? = null,
    val longitude: String? = null
)
