package com.moveup.semicolonltd.domain.repository

import com.moveup.semicolonltd.domain.model.PaginatedNotifications
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotifications(token: String, page: Int, limit: Int): Flow<Result<PaginatedNotifications>>
}
