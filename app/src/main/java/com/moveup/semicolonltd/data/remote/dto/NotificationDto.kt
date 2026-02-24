package com.moveup.semicolonltd.data.remote.dto

import com.moveup.semicolonltd.domain.model.Notification
import com.moveup.semicolonltd.domain.model.PaginatedNotifications
import com.moveup.semicolonltd.domain.model.Pagination
import com.moveup.semicolonltd.data.remote.dto.PaginationDto
import com.google.gson.annotations.SerializedName

data class NotificationDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("data")
    val data: NotificationContentDto,
    @SerializedName("is_read")
    val isRead: Boolean,
    @SerializedName("created_at")
    val createdAt: String
)

data class NotificationContentDto(
    @SerializedName("title")
    val title: String,
    @SerializedName("message")
    val message: String?,
    @SerializedName("type")
    val type: String,
    @SerializedName("match_id")
    val matchId: Long?,
    @SerializedName("playground_id")
    val playgroundId: Long?
)

data class PaginatedNotificationResponseDto(
    @SerializedName("status")
    val status: Int,
    @SerializedName("message")
    val message: String,
    @SerializedName("data")
    val data: NotificationDataWrapperDto,
    @SerializedName("pagination")
    val pagination: PaginationDto
)

data class NotificationDataWrapperDto(
    @SerializedName("data")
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
