package com.example.moveup.domain.repository

import com.example.moveup.core.util.Resource
import com.example.moveup.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUsers(): Flow<Resource<List<User>>>
    suspend fun getUserById(id: Int): Flow<Resource<User>>
    suspend fun insertUser(user: User)
    suspend fun deleteUser(user: User)
}
