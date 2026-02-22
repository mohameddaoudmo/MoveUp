package com.moveup.semicolonltd.data.remote.dto

import com.moveup.semicolonltd.domain.model.User
import com.google.gson.annotations.SerializedName


data class UserDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("FirstName")
    val firstName: String?, 
    @SerializedName("LastName")
    val lastName: String?,
    @SerializedName("name") 
    val name: String?,
    @SerializedName("NickName")
    val nickName: String?,
    @SerializedName("email")
    val email: String,
    @SerializedName("role_id")
    val roleId: Int?,
    @SerializedName("role")
    val role: RoleDto?, // Keep RoleDto as distinct from String if possible, or just use it
    @SerializedName("status")
    val status: Boolean?,
    @SerializedName("image")
    val image: String?,
    @SerializedName("latitude")
    val latitude: String?,
    @SerializedName("longitude")
    val longitude: String?,
    
    // Profile Fields
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("Date_Of_Birth")
    val dateOfBirth: String?,
    @SerializedName("gender")
    val gender: String?,
    @SerializedName("balance")
    val balance: String?,
    @SerializedName("currency")
    val currency: String?,
    @SerializedName("self_Ranking")
    val selfRanking: String?,
    @SerializedName("Nationality")
    val nationality: String?,
    @SerializedName("Bio")
    val bio: String?,
    @SerializedName("Games_Played")
    val gamesPlayed: Int?,
    @SerializedName("reliability_score")
    val reliabilityScore: Int?,
    
    @SerializedName("location")
    val location: LocationItemDto?, // Reusing LocationItemDto from LocationsResponseDto or defining here if not imported
    
    @SerializedName("category")
    val category: CategoryDto?, // Reusing CategoryDto

    @SerializedName("notification_settings")
    val notificationSettings: NotificationSettingsDto?
)

data class NotificationSettingsDto(
    @SerializedName("Toggle")
    val toggle: Boolean?
)

data class RoleDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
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
