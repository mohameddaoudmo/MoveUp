package com.moveup.semicolonltd.data.remote.dto

import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.Organizer
import com.moveup.semicolonltd.domain.model.Player
import com.moveup.semicolonltd.domain.model.Playground
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class MatchDto(
    @SerialName("id")
    val id: Int,
    @SerialName("date")
    val date: String?,
    @SerialName("gender")
    val gender: String?,
    @SerialName("price")
    val price: String?,
    @SerialName("currency")
    val currency: String?,
    @SerialName("status")
    val status: String?,
    @SerialName("name")
    val name: String?,
    @SerialName("players_per_side")
    val playersPerSide: Any?, // Can be String or Int
    @SerialName("start_time")
    val startTime: String?,
    @SerialName("end_time")
    val endTime: String?,
    @SerialName("About")
    val About: String?,
    @SerialName("playground")
    val playground: PlaygroundDto?,
    @SerialName("organizer")
    val organizer: OrganizerDto?,
    @SerialName("players")
    val players: List<PlayerDto>?,
    @SerialName("players_count")
    val playersCount: Int?,
    @SerialName("white_team_players_count")
    val whiteTeamPlayersCount: Int?,
    @SerialName("dark_team_players_count")
    val darkTeamPlayersCount: Int?,
    @SerialName("paid_online")
    val paidOnline: Any?, // Can be Boolean or Int (1/0)
    @SerialName("refund")
    val refund: Any?, // Can be Boolean or Int (1/0)
    @SerialName("created_at")
    val createdAt: String?,
    @SerialName("total_price")
    val totalPrice: Double?,
    @SerialName("updated_at")
    val updatedAt: String?,
    @SerialName("distance")
    val distance: Double?
)

@Serializable
data class PlaygroundDto(
    @SerialName("id")
    val id: Int,
    @SerialName("site_id")
    val siteId: Any?, // Can be Int or String
    @SerialName("name")
    val name: String?,
    @SerialName("owner")
    val owner: String?,
    @SerialName("owner_id")
    val ownerId: Int?,
    @SerialName("address")
    val address: String?,
    @SerialName("city")
    val city: String?,
    @SerialName("telephone")
    val telephone: String?,
    @SerialName("email")
    val email: String?,
    @SerialName("grass_type")
    val grassType: String?,
    @SerialName("accessibility")
    val accessibility: Int?,
    @SerialName("status")
    val status: Any?, // Can be String or Boolean
    @SerialName("disability_parking")
    val disabilityParking: Boolean?,
    @SerialName("disability_activity_areas")
    val disabilityActivityAreas: Boolean?,
    @SerialName("disability_social_areas")
    val disabilitySocialAreas: Boolean?,
    @SerialName("disability_spectator_areas")
    val disabilitySpectatorAreas: Boolean?,
    @SerialName("disability_changing_facilities")
    val disabilityChangingFacilities: Boolean?,
    @SerialName("disability_toilets")
    val disabilityToilets: Boolean?,
    @SerialName("disability_finding_and_reaching_the_entrance")
    val disabilityFindingAndReachingTheEntrance: Boolean?,
    @SerialName("disability_reception_area")
    val disabilityReceptionArea: Boolean?,
    @SerialName("disability_doorways")
    val disabilityDoorways: Boolean?,
    @SerialName("disability_emergency_exits")
    val disabilityEmergencyExits: Boolean?,
    @SerialName("latitude")
    val latitude: Any?, // Can be Double or String
    @SerialName("longitude")
    val longitude: Any?, // Can be Double or String
    @SerialName("distance")
    val distance: Double?,
    @SerialName("average_rating")
    val averageRating: Any?, // Can be String or Number
    @SerialName("category_id")
    val categoryId: Int?,
    @SerialName("category")
    val category: CategoryDto?,
    @SerialName("user")
    val user: OrganizerDto?,
    @SerialName("media")
    val media: List<MediaDto>?,
    @SerialName("slots")
    val slots: List<String>?,
    @SerialName("about")
    val about: String?
)

@Serializable
data class MediaDto(
    @SerialName("id")
    val id: Int,
    @SerialName("url")
    val url: String,
    @SerialName("type")
    val type: String,
    @SerialName("collection")
    val collection: String
)

@Serializable
data class OrganizerDto(
    @SerialName("id")
    val id: Int,
    @SerialName("FirstName")
    val firstName: String?,
    @SerialName("LastName")
    val lastName: String?,
    @SerialName("NickName")
    val nickName: String?,
    @SerialName("email")
    val email: String?,
    @SerialName("phone")
    val phone: String?,
    @SerialName("Date_Of_Birth")
    val dateOfBirth: String?,
    @SerialName("image")
    val image: String?,
    @SerialName("status")
    val status: Boolean?,
    @SerialName("gender")
    val gender: String?,
    @SerialName("balance")
    val balance: String?,
    @SerialName("currency")
    val currency: String?,
    @SerialName("self_Ranking")
    val selfRanking: String?,
    @SerialName("longitude")
    val longitude: String?,
    @SerialName("latitude")
    val latitude: String?,
    @SerialName("average_rating")
    val averageRating: Any? // Can be String or Number
)

@Serializable
data class PlayerDto(
    @SerialName("id")
    val id: Int,
    @SerialName("FirstName")
    val firstName: String?,
    @SerialName("LastName")
    val lastName: String?,
    @SerialName("NickName")
    val nickName: String?,
    @SerialName("email")
    val email: String?,
    @SerialName("phone")
    val phone: String?,
    @SerialName("Date_Of_Birth")
    val dateOfBirth: String?,
    @SerialName("image")
    val image: String?,
    @SerialName("status")
    val status: Boolean?,
    @SerialName("gender")
    val gender: String?,
    @SerialName("balance")
    val balance: String?,
    @SerialName("currency")
    val currency: String?,
    @SerialName("self_Ranking")
    val selfRanking: String?,
    @SerialName("longitude")
    val longitude: String?,
    @SerialName("latitude")
    val latitude: String?,
    @SerialName("team_side")
    val teamSide: String?,
    @SerialName("location")
    val location: PlayerLocationDto?,
    @SerialName("average_rating")
    val averageRating: Any? // Can be String or Number
)

@Serializable
data class PlayerLocationDto(
    @SerialName("id")
    val id: Int,
    @SerialName("name")
    val name: String
)

@Serializable
data class MatchListResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: List<MatchDto>
)

@Serializable
data class PaginatedMatchResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: PaginatedDataDto
)

// Response for /matches/show/{id} endpoint
@Serializable
data class MatchDetailsResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: MatchDto
)

@Serializable
data class PaginatedDataDto(
    @SerialName("data")
    val data: List<MatchDto>,
    @SerialName("pagination")
    val pagination: PaginationDto?
)



// New DTO for Search Endpoint
@Serializable
data class SearchMatchResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: SearchMatchDataDto,
    @SerialName("pagination")
    val pagination: PaginationDto?
)

@Serializable
data class SearchMatchDataDto(
    @SerialName("data")
    val data: List<MatchDto>
)

// Mapper functions
fun MatchDto.toDomain(): Match {
    return Match(
        id = id,
        date = date ?: "",
        gender = gender,
        price = price ?: "0",
        currency = currency ?: "EGP", // Default to EGP if missing
        status = status ?: "active",
        name = name ?: "Match #$id",
        playersPerSide = try {
            when (val v = playersPerSide) {
                is Number -> v.toInt()
                is String -> v.toIntOrNull() ?: 0
                else -> 0
            }
        } catch (e: Exception) { 0 },
        startTime = startTime ?: "",
        endTime = endTime ?: "",
        about = About,
        playground = playground?.toDomain() ?: Playground(
            id = 0, name = "Unknown", owner = "", address = "", city = "",
            telephone = "", email = "", accessibility = 0, grassType = "",
            latitude = "0", longitude = "0", distance = null, categoryId = 0,
            image = "", images = emptyList(), media = emptyList(), slots = emptyList()
        ),
        organizer = organizer?.toDomain() ?: Organizer(
            id = 0, firstName = "Deleted", lastName = "User", nickName = null,
            email = "", phone = "", image = "", gender = null
        ),
        players = players?.map { it.toDomain() } ?: emptyList(),
        playersCount = playersCount ?: 0,
        blueTeamPlayersCount = whiteTeamPlayersCount ?: 0,
        redTeamPlayersCount = darkTeamPlayersCount ?: 0,
        paidOnline = when (paidOnline) {
            is Boolean -> paidOnline
            is Number -> paidOnline.toInt() == 1
            is String -> paidOnline.lowercase() == "true" || paidOnline == "1"
            else -> true // default
        },
        refund = when (refund) {
            is Boolean -> refund
            is Number -> refund.toInt() == 1
            is String -> refund.lowercase() == "true" || refund == "1"
            else -> false // default
        },
        createdAt = createdAt ?: "",
        updatedAt = updatedAt ?: "",
        totalPrice = try {
            when (val v = totalPrice) {
                is Number -> v.toDouble()
                is String -> v.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        } catch (e: Exception) { 0.0 },
        distance = distance
    )
}

fun PlaygroundDto.toDomain(): Playground {
    val imageUrls = media?.filter { it.type == "image" }?.map { it.url } ?: emptyList()
    val mediaList = media?.map { it.toDomain() } ?: emptyList()
    return Playground(
        id = id,
        accessibility = accessibility ?: 0,
        name = name ?: "Unknown Playground",
        owner = owner ?: "",
        address = address ?: "",
        city = city ?: "",
        telephone = telephone ?: "",
        email = email ?: "",
        grassType = grassType ?: "",
        latitude = latitude?.toString() ?: "0.0",
        longitude = longitude?.toString() ?: "0.0",
        distance = distance,
        categoryId = categoryId ?: 0,
        image = imageUrls.firstOrNull() ?: "",
        images = imageUrls,
        media = mediaList,
        slots = slots ?: listOf(),
        about = about,
        disabilityParking = disabilityParking ?: false,
        disabilityActivityAreas = disabilityActivityAreas ?: false,
        disabilitySocialAreas = disabilitySocialAreas ?: false,
        disabilitySpectatorAreas = disabilitySpectatorAreas ?: false,
        disabilityChangingFacilities = disabilityChangingFacilities ?: false,
        disabilityToilets = disabilityToilets ?: false,
        disabilityFindingAndReachingTheEntrance = disabilityFindingAndReachingTheEntrance ?: false,
        disabilityReceptionArea = disabilityReceptionArea ?: false,
        disabilityDoorways = disabilityDoorways ?: false,
        disabilityEmergencyExits = disabilityEmergencyExits ?: false,
        averageRating = try {
            when (averageRating) {
                is Number -> averageRating.toDouble()
                is String -> averageRating.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        } catch (e: Exception) { 0.0 },
        isActive = when (status) {
            is Boolean -> status
            is String -> status.lowercase() == "active" || status.lowercase() == "true"
            is Number -> status.toInt() == 1
            else -> true // default to active if unknown
        }
    )
}

fun MediaDto.toDomain(): com.moveup.semicolonltd.domain.model.Media {
    return com.moveup.semicolonltd.domain.model.Media(
        id = id,
        url = url,
        type = type,
        collection = collection
    )
}

fun OrganizerDto.toDomain(): Organizer {
    return Organizer(
        id = id,
        firstName = firstName ?: "User",
        lastName = lastName ?: "#$id",
        nickName = nickName,
        email = email ?: "",
        phone = phone ?: "",
        image = image ?: "",
        gender = gender,
        averageRating = try {
            when (averageRating) {
                is Number -> averageRating.toDouble()
                is String -> averageRating.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        } catch (e: Exception) { 0.0 }
    )
}

fun PlayerDto.toDomain(): Player {
    return Player(
        id = id,
        firstName = firstName ?: "Player",
        lastName = lastName ?: "#$id",
        nickName = nickName,
        email = email ?: "",
        phone = phone ?: "",
        image = image ?: "",
        gender = gender,
        teamSide = teamSide,
        position = location?.name,
        averageRating = try {
            when (averageRating) {
                is Number -> averageRating.toDouble()
                is String -> averageRating.toDoubleOrNull() ?: 0.0
                else -> 0.0
            }
        } catch (e: Exception) { 0.0 }
    )
}
