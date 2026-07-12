package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class PaginatedReviewResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: PaginatedReviewDataDto,
    @SerialName("pagination")
    val pagination: PaginationDto
)

@Serializable
data class PaginatedReviewDataDto(
    @SerialName("data")
    val reviews: List<ReviewDto>
)

@Serializable
data class ReviewDto(
    @SerialName("id")
    val id: Int,
    @SerialName("user")
    val user: UserDto,
    @SerialName("rating")
    val rating: Int? = null,
    @SerialName("comment")
    val comment: String? = null,
    @SerialName("review_type")
    val reviewType: String,
    @SerialName("reviewable")
    val reviewable: ReviewablePlaygroundDto? = null,
    @SerialName("created_at")
    val createdAt: String,
    @SerialName("updated_at")
    val updatedAt: String
)

@Serializable
data class ReviewablePlaygroundDto(
    @SerialName("id")
    val id: Int,
    @SerialName("Site_ID")
    val siteId: String? = null,
    @SerialName("Name")
    val name: String? = null,
    @SerialName("Owner")
    val owner: String? = null,
    @SerialName("Address")
    val address: String? = null,
    @SerialName("City")
    val city: String? = null,
    @SerialName("Telephone")
    val telephone: String? = null,
    @SerialName("Email")
    val email: String? = null,
    @SerialName("Grass_Type")
    val grassType: String? = null,
    @SerialName("Accessibility")
    val accessibility: String? = null,
    @SerialName("status")
    val status: String? = null,
    @SerialName("Latitude")
    val latitude: Double,
    @SerialName("Longitude")
    val longitude: Double
)

fun ReviewDto.toDomain(): com.moveup.semicolonltd.domain.model.Review {
    return com.moveup.semicolonltd.domain.model.Review(
        id = id,
        user = user.toDomain(),
        rating = rating,
        comment = comment,
        reviewType = reviewType,
        createdAt = createdAt,
        reviewable = reviewable?.toDomain()
    )
}

fun ReviewablePlaygroundDto.toDomain(): com.moveup.semicolonltd.domain.model.ReviewablePlayground {
    return com.moveup.semicolonltd.domain.model.ReviewablePlayground(
        id = id,
        name = name ?: "Unknown",
        address = address,
        city = city,
        owner = owner
    )
}
