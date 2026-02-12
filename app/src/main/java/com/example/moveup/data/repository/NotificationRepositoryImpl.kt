package com.example.moveup.data.repository

import com.example.moveup.data.remote.api.ApiService
import com.example.moveup.data.remote.dto.toDomain
import com.example.moveup.domain.model.PaginatedNotifications
import com.example.moveup.domain.repository.NotificationRepository
import com.example.moveup.domain.repository.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : NotificationRepository {

    override fun getNotifications(token: String, page: Int, limit: Int): Flow<Result<PaginatedNotifications>> = flow {
        emit(Result.Loading)
        try {
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.getNotifications(formattedToken, page, limit)
            
            if (response.status == 200) {
                 emit(Result.Success(response.toDomain()))
            } else {
                 emit(Result.Error(Exception(response.message)))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }
}
