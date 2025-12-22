package com.example.moveup.domain.repository

import com.example.moveup.core.util.Resource
import com.example.moveup.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUsers(): Flow<Resource<List<User>>>
    suspend fun getUserById(id: Int): Flow<Resource<User>>
    suspend fun insertUser(user: User)
    suspend fun deleteUser(user: User)
    
    suspend fun signupPlayer(fields: Map<String, String>): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
    suspend fun signupPlaygroundMaster(fields: Map<String, String>): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
    
    suspend fun login(email: String, password: String): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
}
