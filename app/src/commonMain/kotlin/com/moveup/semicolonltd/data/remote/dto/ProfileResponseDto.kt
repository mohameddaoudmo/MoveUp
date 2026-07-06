package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ProfileResponseDto(
    val status: Int,
    val message: String,
    val data: ProfileData?,
    val error: Map<String, String>? = null
)

@Serializable
data class ProfileData(
    val user: UserDto
)

@Serializable
data class UserProfileDto(
    val id: Int,
    @SerialName("FirstName") val firstName: String,
    @SerialName("LastName") val lastName: String,
    val email: String,
    val phone: String,
    val image: String?, // Can be null or URL
    // Adding other fields from JSON just in case, though image is priority
    @SerialName("self_Ranking") val selfRanking: String?,
    val balance: String?,
    val currency: String?,
    val latitude: String?,
    val longitude: String?
)
