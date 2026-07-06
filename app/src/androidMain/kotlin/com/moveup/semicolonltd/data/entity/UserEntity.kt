package com.moveup.semicolonltd.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.moveup.semicolonltd.domain.model.User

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
        longitude = longitude,
        // Entity doesn't store these details yet
        phone = null,
        dateOfBirth = null,
        gender = null,
        balance = null,
        currency = null,
        selfRanking = null,
        gamesPlayed = null,
        reliabilityScore = null,
        bio = null,
        nationality = null,
        location = null,
        category = null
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
