package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PaginatedReviewResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: PaginatedReviewDataDto,
    @SerializedName("pagination")
    val pagination: PaginationDto
)

data class PaginatedReviewDataDto(
    @SerializedName("data")
    val reviews: List<ReviewDto>
)

data class ReviewDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("user")
    val user: UserDto,
    @SerializedName("rating")
    val rating: Int?,
    @SerializedName("comment")
    val comment: String?,
    @SerializedName("review_type")
    val reviewType: String,
    @SerializedName("reviewable")
    val reviewable: ReviewablePlaygroundDto?,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

data class ReviewablePlaygroundDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("Site_ID")
    val siteId: String?,
    @SerializedName("Name")
    val name: String?,
    @SerializedName("Owner")
    val owner: String?,
    @SerializedName("Address")
    val address: String?,
    @SerializedName("City")
    val city: String?,
    @SerializedName("Telephone")
    val telephone: String?,
    @SerializedName("Email")
    val email: String?,
    @SerializedName("Grass_Type")
    val grassType: String?,
    @SerializedName("Accessibility")
    val accessibility: String?,
    @SerializedName("status")
    val status: String?,
    @SerializedName("Latitude")
    val latitude: Double,
    @SerializedName("Longitude")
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
