package com.moveup.semicolonltd.data.remote.dto

import com.moveup.semicolonltd.domain.model.User
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName


@Serializable
data class UserDto(
    @SerialName("id")
    val id: Int,
    @SerialName("FirstName")
    val firstName: String?, 
    @SerialName("LastName")
    val lastName: String?,
    @SerialName("name") 
    val name: String?,
    @SerialName("NickName")
    val nickName: String?,
    @SerialName("email")
    val email: String,
    @SerialName("role_id")
    val roleId: Int?,
    @SerialName("role")
    val role: RoleDto?, // Keep RoleDto as distinct from String if possible, or just use it
    @SerialName("status")
    val status: Boolean?,
    @SerialName("image")
    val image: String?,
    @SerialName("latitude")
    val latitude: String?,
    @SerialName("longitude")
    val longitude: String?,
    
    // Profile Fields
    @SerialName("phone")
    val phone: String?,
    @SerialName("Date_Of_Birth")
    val dateOfBirth: String?,
    @SerialName("gender")
    val gender: String?,
    @SerialName("balance")
    val balance: String?,
    @SerialName("currency")
    val currency: String?,
    @SerialName("self_Ranking")
    val selfRanking: String?,
    @SerialName("Nationality")
    val nationality: String?,
    @SerialName("Bio")
    val bio: String?,
    @SerialName("Games_Played")
    val gamesPlayed: Int?,
    @SerialName("reliability_score")
    val reliabilityScore: Int?,
    
    @SerialName("location")
    val location: LocationItemDto?, // Reusing LocationItemDto from LocationsResponseDto or defining here if not imported
    
    @SerialName("category")
    val category: CategoryDto?, // Reusing CategoryDto

    @SerialName("notification_settings")
    val notificationSettings: NotificationSettingsDto?
)

@Serializable
data class NotificationSettingsDto(
    @SerialName("Toggle")
    val toggle: Boolean?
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
