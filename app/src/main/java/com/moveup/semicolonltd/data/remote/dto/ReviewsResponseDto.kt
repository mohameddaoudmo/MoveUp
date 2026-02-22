package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UserReviewsResponseDto(
    val status: Int,
    val message: String,
    val data: UserReviewsDataDto, // data object wrapping the list
    val pagination: PaginationDto?
)

data class UserReviewsDataDto(
    val data: List<UserReviewDto>
)

data class UserReviewDto(
    val id: Int,
    val user: UserDto, // The reviewer
    val rating: Int,
    val comment: String?,
    @SerializedName("review_type")
    val reviewType: String?,
    @SerializedName("created_at")
    val createdAt: String?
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

