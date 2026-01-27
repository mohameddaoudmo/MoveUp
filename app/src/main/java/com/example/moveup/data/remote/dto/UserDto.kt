package com.example.moveup.data.remote.dto

import com.example.moveup.domain.model.User
import com.google.gson.annotations.SerializedName


data class UserDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("FirstName")
    val firstName: String?, 
    @SerializedName("LastName")
    val lastName: String?,
    @SerializedName("name") // Keep for backward compatibility if needed, or remove if not in JSON
    val name: String?,
    @SerializedName("email")
    val email: String,
    @SerializedName("role_id")
    val roleId: Int?,
    @SerializedName("role")
    val role: RoleDto?,
    @SerializedName("status")
    val status: Boolean?,
    @SerializedName("image")
    val image: String?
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
        name = firstName ?: name ?: "", // Fallback to name or empty
        email = email,
        role = role?.name ?: "player", // Default to player if missing
        image = image
    )
}
