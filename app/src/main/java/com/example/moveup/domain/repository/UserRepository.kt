package com.example.moveup.domain.repository

import com.example.moveup.core.util.Resource
import com.example.moveup.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun getUsers(): Flow<Resource<List<User>>>
    suspend fun getUserById(id: Int): Flow<Resource<User>>
    suspend fun insertUser(user: User)
    suspend fun deleteUser(user: User)
    
    suspend fun signupPlayer(fields: Map<String, okhttp3.RequestBody>, image: okhttp3.MultipartBody.Part?): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
    suspend fun signupPlaygroundMaster(fields: Map<String, String>): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
    
    suspend fun getLocations(): Flow<Resource<com.example.moveup.data.remote.dto.LocationsResponseDto>>
    suspend fun getProfile(token: String): Flow<Resource<com.example.moveup.data.remote.dto.ProfileResponseDto>>
    suspend fun login(email: String, password: String): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
    suspend fun validateRequest(request: com.example.moveup.data.remote.dto.ValidateRequestDto): Flow<Resource<com.example.moveup.data.remote.dto.ValidateResponseDto>>
    suspend fun verifyOtp(email: String, otp: String): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
    suspend fun verifyOtpPassword(email: String, otp: String): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
    suspend fun resendOtp(email: String): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
    suspend fun forgetPassword(email: String): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
    suspend fun resetPassword(email: String, otp: String, password: String): Flow<Resource<com.example.moveup.data.remote.dto.AuthResponseDto>>
}
