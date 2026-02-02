package com.example.moveup.domain.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val image: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)
