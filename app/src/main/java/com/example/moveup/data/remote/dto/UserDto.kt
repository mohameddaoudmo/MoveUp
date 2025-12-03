package com.example.moveup.data.remote.dto

import com.example.moveup.domain.model.User
import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String
)

fun UserDto.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email
    )
}
