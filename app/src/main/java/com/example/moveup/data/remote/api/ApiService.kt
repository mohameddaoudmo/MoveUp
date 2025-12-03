package com.example.moveup.data.remote.api

import com.example.moveup.data.remote.dto.UserDto
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    
    @GET("users")
    suspend fun getUsers(): List<UserDto>
    
    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: Int): UserDto
    
    companion object {
        const val BASE_URL = "https://jsonplaceholder.typicode.com/"
    }
}
