package com.moveup.semicolonltd.data.remote.dto

import com.moveup.semicolonltd.domain.model.User
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName


@Serializable
data class UserDto(
    @SerialName("id")
    val id: Int,
    @SerialName("FirstName")
    val firstName: String? = null, 
    @SerialName("LastName")
    val lastName: String? = null,
    @SerialName("name") 
    val name: String? = null,
    @SerialName("NickName")
    val nickName: String? = null,
    @SerialName("email")
    val email: String,
    @SerialName("role_id")
    val roleId: Int? = null,
    @SerialName("role")
    val role: RoleDto? = null, // Keep RoleDto as distinct from String if possible, or just use it
    @SerialName("status")
    val status: Boolean? = null,
    @SerialName("image")
    val image: String? = null,
    @SerialName("latitude")
    val latitude: String? = null,
    @SerialName("longitude")
    val longitude: String? = null,
    
    // Profile Fields
    @SerialName("phone")
    val phone: String? = null,
    @SerialName("Date_Of_Birth")
    val dateOfBirth: String? = null,
    @SerialName("gender")
    val gender: String? = null,
    @SerialName("balance")
    val balance: String? = null,
    @SerialName("currency")
    val currency: String? = null,
    @SerialName("self_Ranking")
    val selfRanking: String? = null,
    @SerialName("Nationality")
    val nationality: String? = null,
    @SerialName("Bio")
    val bio: String? = null,
    @SerialName("Games_Played")
    val gamesPlayed: Int? = null,
    @SerialName("reliability_score")
    val reliabilityScore: Int? = null,
    
    @SerialName("location")
    val location: LocationItemDto? = null, // Reusing LocationItemDto from LocationsResponseDto or defining here if not imported
    
    @SerialName("category")
    val category: CategoryDto? = null, // Reusing CategoryDto

    @SerialName("notification_settings")
    val notificationSettings: NotificationSettingsDto? = null
)

@Serializable
data class NotificationSettingsDto(
    @SerialName("Toggle")
    val toggle: Boolean? = null
)

@Serializable
data class RoleDto(
    @SerialName("id")
    val id: Int,
    @SerialName("name")
    val name: String
)

fun UserDto.toDomain(): User {
    return User(
        id = id,
        name = firstName  + " " + lastName ?: name ?: "",
        nickName = nickName,
        email = email,
        role = role?.name ?: "player",
        image = image,
        latitude = latitude?.toDoubleOrNull(),
        longitude = longitude?.toDoubleOrNull(),
        phone = phone,
        dateOfBirth = dateOfBirth,
        gender = gender,
        balance = balance,
        currency = currency,
        selfRanking = selfRanking,
        gamesPlayed = gamesPlayed,
        reliabilityScore = reliabilityScore,
        bio = bio,
        nationality = nationality,
        location = location?.name,
        category = category?.name,
        notificationEnabled = notificationSettings?.toggle == true
    )
}
