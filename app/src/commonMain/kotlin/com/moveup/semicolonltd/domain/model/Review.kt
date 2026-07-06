package com.moveup.semicolonltd.domain.model

data class Review(
    val id: Int,
    val user: User,
    val rating: Int?,
    val comment: String?,
    val reviewType: String,
    val createdAt: String,
    val reviewable: ReviewablePlayground?
)

data class ReviewablePlayground(
    val id: Int,
    val name: String,
    val address: String?,
    val city: String?,
    val owner: String?
)

data class PaginatedReviews(
    val reviews: List<Review>,
    val pagination: Pagination
)
