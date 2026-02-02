package com.example.moveup.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.moveup.domain.model.User

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)

fun UserEntity.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email,
        role = role,
        latitude = latitude,
        longitude = longitude
    )
}

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        name = name,
        email = email,
        role = role,
        latitude = latitude,
        longitude = longitude
    )
}
