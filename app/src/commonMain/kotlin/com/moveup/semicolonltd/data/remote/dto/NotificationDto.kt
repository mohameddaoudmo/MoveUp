package com.moveup.semicolonltd.data.remote.dto

import com.moveup.semicolonltd.domain.model.Notification
import com.moveup.semicolonltd.domain.model.PaginatedNotifications
import com.moveup.semicolonltd.domain.model.Pagination
import com.moveup.semicolonltd.data.remote.dto.PaginationDto
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class NotificationDto(
    @SerialName("id")
    val id: String,
    @SerialName("data")
    val data: NotificationContentDto,
    @SerialName("is_read")
    val isRead: Boolean,
    @SerialName("created_at")
    val createdAt: String
)

@Serializable
data class NotificationContentDto(
    @SerialName("title")
    val title: String,
    @SerialName("message")
    val message: String? = null,
    @SerialName("type")
    val type: String,
    @SerialName("match_id")
    val matchId: Long? = null,
    @SerialName("playground_id")
    val playgroundId: Long? = null
)

@Serializable
data class PaginatedNotificationResponseDto(
    @SerialName("status")
    val status: Int,
    @SerialName("message")
    val message: String,
    @SerialName("data")
    val data: NotificationDataWrapperDto,
    @SerialName("pagination")
    val pagination: PaginationDto
)

@Serializable
data class NotificationDataWrapperDto(
    @SerialName("data")
    val notifications: List<NotificationDto>
)

fun NotificationDto.toDomain(): Notification {
    return Notification(
        id = id,
        title = data.title,
        message = data.message,
        type = data.type,
        matchId = data.matchId,
        playgroundId = data.playgroundId,
        isRead = isRead,
        createdAt = createdAt
    )
}

fun PaginatedNotificationResponseDto.toDomain(): PaginatedNotifications {
    return PaginatedNotifications(
        notifications = data.notifications.map { it.toDomain() },
        pagination = Pagination(
            total = pagination.total,
            lastPage = pagination.lastPage,
            totalPages = pagination.totalPages,
            perPage = pagination.perPage,
            currentPage = pagination.currentPage,
            nextPageUrl = pagination.nextPageUrl,
            prevPageUrl = pagination.prevPageUrl
        )
    )
}
