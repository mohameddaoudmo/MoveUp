package com.moveup.semicolonltd.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.moveup.semicolonltd.data.local.Converters
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.Organizer
import com.moveup.semicolonltd.domain.model.Player
import com.moveup.semicolonltd.domain.model.Playground

@Entity(tableName = "matches")
@TypeConverters(Converters::class)
data class MatchEntity(
    @PrimaryKey val id: Int,
    val date: String,
    val gender: String?,
    val price: String,
    val status: String,
    val name: String,
    val playersPerSide: Int,
    val startTime: String,
    val endTime: String,
    val about: String?,
    val playground: Playground,
    val organizer: Organizer,
    val players: List<Player>,
    val playersCount: Int,
    val blueTeamPlayersCount: Int,
    val redTeamPlayersCount: Int,
    val paidOnline: Boolean,
    val refund: Boolean,
    val currency: String,
    val createdAt: String,
    val updatedAt: String,
    val distance: Double?
)

fun MatchEntity.toDomain(): Match {
    return Match(
        id = id,
        date = date,
        gender = gender,
        price = price,
        currency = currency, 
        status = status,
        name = name,
        playersPerSide = playersPerSide,
        startTime = startTime,
        endTime = endTime,
        about = about,
        playground = playground,
        organizer = organizer,
        players = players,
        playersCount = playersCount,
        blueTeamPlayersCount = blueTeamPlayersCount,
        redTeamPlayersCount = redTeamPlayersCount,
        paidOnline = paidOnline,
        refund = refund,
        createdAt = createdAt,
        updatedAt = updatedAt,
        distance = distance
    )
}

fun Match.toEntity(): MatchEntity {
    return MatchEntity(
        id = id,
        date = date,
        gender = gender,
        price = price,
        status = status,
        name = name,
        playersPerSide = playersPerSide,
        startTime = startTime,
        endTime = endTime,
        about = about,
        playground = playground,
        organizer = organizer,
        players = players,
        playersCount = playersCount,
        blueTeamPlayersCount = blueTeamPlayersCount,
        redTeamPlayersCount = redTeamPlayersCount,
        paidOnline = paidOnline,
        refund = refund,
        currency = currency,
        createdAt = createdAt,
        updatedAt = updatedAt,
        distance = distance
    )
}
