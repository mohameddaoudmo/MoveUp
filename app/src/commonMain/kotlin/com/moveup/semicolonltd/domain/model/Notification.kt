package com.moveup.semicolonltd.domain.model

data class Notification(
    val id: String,
    val title: String,
    val message: String?,  // Made nullable since API can return null
    val type: String,
    val matchId: Long?,
    val playgroundId: Long?,
    val isRead: Boolean,
    val createdAt: String
)

data class PaginatedNotifications(
    val notifications: List<Notification>,
    val pagination: Pagination
)
