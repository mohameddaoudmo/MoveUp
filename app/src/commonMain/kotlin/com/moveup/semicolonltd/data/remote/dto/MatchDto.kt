package com.moveup.semicolonltd.data.remote.dto

import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.Organizer
import com.moveup.semicolonltd.domain.model.Player
import com.moveup.semicolonltd.domain.model.Playground
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.SerialName

@Serializable
data class MatchDto(
    @SerialName("id")
    val id: Int,
    @SerialName("date")
    val date: String? = null,
    @SerialName("gender")
    val gender: String? = null,
    @SerialName("price")
    val price: String? = null,
    @SerialName("currency")
    val currency: String? = null,
    @SerialName("status")
    val status: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("players_per_side")
    val playersPerSide: JsonElement? = null, // Can be String or Int
    @SerialName("start_time")
    val startTime: String? = null,
    @SerialName("end_time")
    val endTime: String? = null,
    @SerialName("About")
    val About: String? = null,
    @SerialName("playground")
    val playground: PlaygroundDto? = null,
    @SerialName("organizer")
    val organizer: OrganizerDto? = null,
    @SerialName("players")
    val players: List<PlayerDto>? = null,
    @SerialName("players_count")
    val playersCount: Int? = null,
    @SerialName("white_team_players_count")
    val whiteTeamPlayersCount: Int? = null,
    @SerialName("dark_team_players_count")
    val darkTeamPlayersCount: Int? = null,
    @SerialName("paid_online")
    val paidOnline: JsonElement? = null, // Can be Boolean or Int (1/0)
    @SerialName("refund")
    val refund: JsonElement? = null, // Can be Boolean or Int (1/0)
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("total_price")
    val totalPrice: Double? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null,
    @SerialName("distance")
    val distance: Double? = null
)

@Serializable
data class PlaygroundDto(
    @SerialName("id")
    val id: Int,
    @SerialName("site_id")
    val siteId: JsonElement? = null, // Can be Int or String
    @SerialName("name")
    val name: String? = null,
    @SerialName("owner")
    val owner: String? = null,
    @SerialName("owner_id")
    val ownerId: Int? = null,
    @SerialName("address")
    val address: String? = null,
    @SerialName("city")
    val city: String? = null,
    @SerialName("telephone")
    val telephone: String? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("grass_type")
    val grassType: String? = null,
    @SerialName("accessibility")
    val accessibility: Int? = null,
    @SerialName("status")
    val status: JsonElement? = null, // Can be String or Boolean
    @SerialName("disability_parking")
    val disabilityParking: Boolean? = null,
    @SerialName("disability_activity_areas")
    val disabilityActivityAreas: Boolean? = null,
    @SerialName("disability_social_areas")
    val disabilitySocialAreas: Boolean? = null,
    @SerialName("disability_spectator_areas")
    val disabilitySpectatorAreas: Boolean? = null,
    @SerialName("disability_changing_facilities")
    val disabilityChangingFacilities: Boolean? = null,
    @SerialName("disability_toilets")
    val disabilityToilets: Boolean? = null,
    @SerialName("disability_finding_and_reaching_the_entrance")
    val disabilityFindingAndReachingTheEntrance: Boolean? = null,
    @SerialName("disability_reception_area")
    val disabilityReceptionArea: Boolean? = null,
    @SerialName("disability_doorways")
    val disabilityDoorways: Boolean? = null,
    @SerialName("disability_emergency_exits")
    val disabilityEmergencyExits: Boolean? = null,
    @SerialName("latitude")
    val latitude: JsonElement? = null, // Can be Double or String
    @SerialName("longitude")
    val longitude: JsonElement? = null, // Can be Double or String
    @SerialName("distance")
    val distance: Double? = null,
    @SerialName("average_rating")
    val averageRating: JsonElement? = null, // Can be String or Number
    @SerialName("category_id")
    val categoryId: Int? = null,
    @SerialName("category")
    val category: CategoryDto? = null,
    @SerialName("user")
    val user: OrganizerDto? = null,
    @SerialName("media")
    val media: List<MediaDto>? = null,
    @SerialName("slots")
    val slots: List<String>? = null,
    @SerialName("about")
    val about: String? = null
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
    val firstName: String? = null,
    @SerialName("LastName")
    val lastName: String? = null,
    @SerialName("NickName")
    val nickName: String? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("phone")
    val phone: String? = null,
    @SerialName("Date_Of_Birth")
    val dateOfBirth: String? = null,
    @SerialName("image")
    val image: String? = null,
    @SerialName("status")
    val status: Boolean? = null,
    @SerialName("gender")
    val gender: String? = null,
    @SerialName("balance")
    val balance: String? = null,
    @SerialName("currency")
    val currency: String? = null,
    @SerialName("self_Ranking")
    val selfRanking: String? = null,
    @SerialName("longitude")
    val longitude: String? = null,
    @SerialName("latitude")
    val latitude: String? = null,
    @SerialName("average_rating")
    val averageRating: JsonElement? = null // Can be String or Number
)

@Serializable
data class PlayerDto(
    @SerialName("id")
    val id: Int,
    @SerialName("FirstName")
    val firstName: String? = null,
    @SerialName("LastName")
    val lastName: String? = null,
    @SerialName("NickName")
    val nickName: String? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("phone")
    val phone: String? = null,
    @SerialName("Date_Of_Birth")
    val dateOfBirth: String? = null,
    @SerialName("image")
    val image: String? = null,
    @SerialName("status")
    val status: Boolean? = null,
    @SerialName("gender")
    val gender: String? = null,
    @SerialName("balance")
    val balance: String? = null,
    @SerialName("currency")
    val currency: String? = null,
    @SerialName("self_Ranking")
    val selfRanking: String? = null,
    @SerialName("longitude")
    val longitude: String? = null,
    @SerialName("latitude")
    val latitude: String? = null,
    @SerialName("team_side")
    val teamSide: String? = null,
    @SerialName("location")
    val location: PlayerLocationDto? = null,
    @SerialName("average_rating")
    val averageRating: JsonElement? = null // Can be String or Number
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
    val pagination: PaginationDto? = null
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
    val pagination: PaginationDto? = null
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
        playersPerSide = playersPerSide?.let {
            if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toIntOrNull() ?: 0
            else 0
        } ?: 0,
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
        paidOnline = paidOnline?.let {
            if (it is JsonPrimitive) {
                it.content.lowercase() == "true" || it.content == "1"
            } else true
        } ?: true,
        refund = refund?.let {
            if (it is JsonPrimitive) {
                it.content.lowercase() == "true" || it.content == "1"
            } else false
        } ?: false,
        createdAt = createdAt ?: "",
        updatedAt = updatedAt ?: "",
        totalPrice = totalPrice ?: 0.0,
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
        averageRating = averageRating?.let {
            if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toDoubleOrNull() ?: 0.0
            else 0.0
        } ?: 0.0,
        isActive = status?.let {
            if (it is kotlinx.serialization.json.JsonPrimitive) {
                it.content.lowercase() == "active" || it.content.lowercase() == "true" || it.content == "1"
            } else true
        } ?: true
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
        averageRating = averageRating?.let {
            if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toDoubleOrNull() ?: 0.0
            else 0.0
        } ?: 0.0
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
        averageRating = averageRating?.let {
            if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toDoubleOrNull() ?: 0.0
            else 0.0
        } ?: 0.0
    )
}
