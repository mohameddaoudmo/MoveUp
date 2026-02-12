package com.example.moveup.domain.repository

import com.example.moveup.domain.model.PaginatedNotifications
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotifications(token: String, page: Int, limit: Int): Flow<Result<PaginatedNotifications>>
}
