package com.moveup.semicolonltd.domain.model

data class User(
    val id: Int,
    val name: String,
    val nickName: String? = null,
    val email: String,
    val role: String,
    val image: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    
    // Profile Fields
    val phone: String? = null,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val balance: String? = null,
    val currency: String? = null,
    val selfRanking: String? = null,
    val gamesPlayed: Int? = null,
    val reliabilityScore: Int? = null,
    val bio: String? = null,
    val nationality: String? = null,
    val location: String? = null, // Store name for simplicity or ID if needed
    val category: String? = null, // Store name for simplicity
    val notificationEnabled: Boolean = false
)
