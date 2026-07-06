package com.moveup.semicolonltd.domain.model

data class Match(
    val id: Int,
    val date: String,
    val gender: String?,
    val price: String,
    val currency: String,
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
    val createdAt: String,
    val updatedAt: String,
    val totalPrice: Double? = null,
    val distance: Double?
)

data class Playground(
    val id: Int,
    val name: String,
    val owner: String,
    val address: String,
    val city: String,
    val telephone: String,
    val email: String,
    val accessibility: Int,

    val grassType: String,
    val latitude: String,
    val longitude: String,
    val distance: Double?,
    val categoryId: Int,
    val image: String,
    val images: List<String>,
    val media: List<Media> = emptyList(),
    val slots: List<String>,
    val about: String? = null,
    val averageRating: Double = 0.0,
    val isActive: Boolean = true,
    // Disability Features
    val disabilityParking: Boolean = false,
    val disabilityActivityAreas: Boolean = false,
    val disabilitySocialAreas: Boolean = false,
    val disabilitySpectatorAreas: Boolean = false,
    val disabilityChangingFacilities: Boolean = false,
    val disabilityToilets: Boolean = false,
    val disabilityFindingAndReachingTheEntrance: Boolean = false,
    val disabilityReceptionArea: Boolean = false,
    val disabilityDoorways: Boolean = false,
    val disabilityEmergencyExits: Boolean = false
)

data class Media(
    val id: Int,
    val url: String,
    val type: String, // "image" or "video"
    val collection: String
)

data class Organizer(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val nickName: String?,
    val email: String,
    val phone: String,
    val image: String,
    val gender: String?,
    val averageRating: Double = 0.0
)

data class Player(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val nickName: String?,
    val email: String,
    val phone: String,
    val image: String,
    val gender: String?,
    val teamSide: String?,
    val position: String?,
    val averageRating: Double = 0.0
)

data class Pagination(
    val total: Int,
    val lastPage: Int,
    val totalPages: Int,
    val perPage: Int,
    val currentPage: Int,
    val nextPageUrl: String?,
    val prevPageUrl: String?
)

data class PaginatedMatches(
    val matches: List<Match>,
    val pagination: Pagination
)
