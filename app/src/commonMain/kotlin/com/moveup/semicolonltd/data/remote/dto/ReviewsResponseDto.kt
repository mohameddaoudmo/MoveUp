package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class UserReviewsResponseDto(
    val status: Int,
    val message: String,
    val data: UserReviewsDataDto, // data object wrapping the list
    val pagination: PaginationDto? = null
)

@Serializable
data class UserReviewsDataDto(
    val data: List<UserReviewDto>
)

@Serializable
data class UserReviewDto(
    val id: Int,
    val user: UserDto, // The reviewer
    val rating: Int,
    val comment: String? = null,
    @SerialName("review_type")
    val reviewType: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null
    // We ignore 'reviewable' here since strictly we don't need it to show the review
)

fun UserReviewDto.toDomain(): com.moveup.semicolonltd.domain.model.Review {
    return com.moveup.semicolonltd.domain.model.Review(
        id = id,
        user = user.toDomain(),
        rating = rating,
        comment = comment,
        reviewType = reviewType ?: "user",
        createdAt = createdAt ?: "",
        reviewable = null
    )
}

