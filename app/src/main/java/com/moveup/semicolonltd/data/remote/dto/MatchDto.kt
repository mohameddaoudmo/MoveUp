package com.moveup.semicolonltd.data.remote.dto

import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.Organizer
import com.moveup.semicolonltd.domain.model.Player
import com.moveup.semicolonltd.domain.model.Playground
import com.google.gson.annotations.SerializedName

data class MatchDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("date")
    val date: String?,
    @SerializedName("gender")
    val gender: String?,
    @SerializedName("price")
    val price: String?,
    @SerializedName("currency")
    val currency: String?,
    @SerializedName("status")
    val status: String?,
    @SerializedName("name")
    val name: String?,
    @SerializedName("players_per_side")
    val playersPerSide: Any?, // Can be String or Int
    @SerializedName("start_time")
    val startTime: String?,
    @SerializedName("end_time")
    val endTime: String?,
    @SerializedName("About")
    val About: String?,
    @SerializedName("playground")
    val playground: PlaygroundDto?,
    @SerializedName("organizer")
    val organizer: OrganizerDto?,
    @SerializedName("players")
    val players: List<PlayerDto>?,
    @SerializedName("players_count")
    val playersCount: Int?,
    @SerializedName("white_team_players_count")
    val whiteTeamPlayersCount: Int?,
    @SerializedName("dark_team_players_count")
    val darkTeamPlayersCount: Int?,
    @SerializedName("paid_online")
    val paidOnline: Any?, // Can be Boolean or Int (1/0)
    @SerializedName("refund")
    val refund: Any?, // Can be Boolean or Int (1/0)
    @SerializedName("created_at")
    val createdAt: String?,
    @SerializedName("total_price")
    val totalPrice: Double?,
    @SerializedName("updated_at")
    val updatedAt: String?,
    @SerializedName("distance")
    val distance: Double?
)

data class PlaygroundDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("site_id")
    val siteId: Any?, // Can be Int or String
    @SerializedName("name")
    val name: String?,
    @SerializedName("owner")
    val owner: String?,
    @SerializedName("owner_id")
    val ownerId: Int?,
    @SerializedName("address")
    val address: String?,
    @SerializedName("city")
    val city: String?,
    @SerializedName("telephone")
    val telephone: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("grass_type")
    val grassType: String?,
    @SerializedName("accessibility")
    val accessibility: Int?,
    @SerializedName("status")
    val status: Any?, // Can be String or Boolean
    @SerializedName("disability_parking")
    val disabilityParking: Boolean?,
    @SerializedName("disability_activity_areas")
    val disabilityActivityAreas: Boolean?,
    @SerializedName("disability_social_areas")
    val disabilitySocialAreas: Boolean?,
    @SerializedName("disability_spectator_areas")
    val disabilitySpectatorAreas: Boolean?,
    @SerializedName("disability_changing_facilities")
    val disabilityChangingFacilities: Boolean?,
    @SerializedName("disability_toilets")
    val disabilityToilets: Boolean?,
    @SerializedName("disability_finding_and_reaching_the_entrance")
    val disabilityFindingAndReachingTheEntrance: Boolean?,
    @SerializedName("disability_reception_area")
    val disabilityReceptionArea: Boolean?,
    @SerializedName("disability_doorways")
    val disabilityDoorways: Boolean?,
    @SerializedName("disability_emergency_exits")
    val disabilityEmergencyExits: Boolean?,
    @SerializedName("latitude")
    val latitude: Any?, // Can be Double or String
    @SerializedName("longitude")
    val longitude: Any?, // Can be Double or String
    @SerializedName("distance")
    val distance: Double?,
    @SerializedName("average_rating")
    val averageRating: Any?, // Can be String or Number
    @SerializedName("category_id")
    val categoryId: Int?,
    @SerializedName("category")
    val category: CategoryDto?,
    @SerializedName("user")
    val user: OrganizerDto?,
    @SerializedName("media")
    val media: List<MediaDto>?,
    @SerializedName("slots")
    val slots: List<String>?,
    @SerializedName("about")
    val about: String?
)

data class MediaDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("url")
    val url: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("collection")
    val collection: String
)

data class OrganizerDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("FirstName")
    val firstName: String?,
    @SerializedName("LastName")
    val lastName: String?,
    @SerializedName("NickName")
    val nickName: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("Date_Of_Birth")
    val dateOfBirth: String?,
    @SerializedName("image")
    val image: String?,
    @SerializedName("status")
    val status: Boolean?,
    @SerializedName("gender")
    val gender: String?,
    @SerializedName("balance")
    val balance: String?,
    @SerializedName("currency")
    val currency: String?,
    @SerializedName("self_Ranking")
    val selfRanking: String?,
    @SerializedName("longitude")
    val longitude: String?,
    @SerializedName("latitude")
    val latitude: String?,
    @SerializedName("average_rating")
    val averageRating: Any? // Can be String or Number
)

data class PlayerDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("FirstName")
    val firstName: String?,
    @SerializedName("LastName")
    val lastName: String?,
    @SerializedName("NickName")
    val nickName: String?,
    @SerializedName("email")
    val email: String?,
    @SerializedName("phone")
    val phone: String?,
    @SerializedName("Date_Of_Birth")
    val dateOfBirth: String?,
    @SerializedName("image")
    val image: String?,
    @SerializedName("status")
    val status: Boolean?,
    @SerializedName("gender")
    val gender: String?,
    @SerializedName("balance")
    val balance: String?,
    @SerializedName("currency")
    val currency: String?,
    @SerializedName("self_Ranking")
    val selfRanking: String?,
    @SerializedName("longitude")
    val longitude: String?,
    @SerializedName("latitude")
    val latitude: String?,
    @SerializedName("team_side")
    val teamSide: String?,
    @SerializedName("location")
    val location: PlayerLocationDto?,
    @SerializedName("average_rating")
    val averageRating: Any? // Can be String or Number
)

data class PlayerLocationDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String
)

data class MatchListResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: List<MatchDto>
)

data class PaginatedMatchResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: PaginatedDataDto
)

// Response for /matches/show/{id} endpoint
data class MatchDetailsResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: MatchDto
)

data class PaginatedDataDto(
    @SerializedName("data")
    val data: List<MatchDto>,
    @SerializedName("pagination")
    val pagination: PaginationDto?
)



// New DTO for Search Endpoint
data class SearchMatchResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: SearchMatchDataDto,
    @SerializedName("pagination")
    val pagination: PaginationDto?
)

data class SearchMatchDataDto(
    @SerializedName("data")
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
