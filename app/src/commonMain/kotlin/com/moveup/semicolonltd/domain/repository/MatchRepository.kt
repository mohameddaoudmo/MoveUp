package com.moveup.semicolonltd.domain.repository

import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.PaginatedMatches
import kotlinx.coroutines.flow.Flow

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Throwable) : Result<Nothing>()
    object Loading : Result<Nothing>()
}

data class MatchFilters(
    val query: String? = null,
    val sortBy: String? = null,
    val sortOrder: String? = null,
    val playersPerSide: Int? = null,
    val price: String? = null,
    val startTime: String? = null,
    val endTime: String? = null,
    val limit: Int? = null,
    val gender: String? = null,
    val date: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

interface MatchRepository {
    fun getNearbyMatches(
        latitude: Double,
        longitude: Double,
        limit: Int = 5
    ): Flow<Result<List<Match>>>
    
    fun getAllMatches(
        page: Int = 1,
        filters: MatchFilters = MatchFilters()
    ): Flow<Result<PaginatedMatches>>
    
    fun getMatchById(
        id: String
    ): Flow<Result<Match>>
    
    fun joinMatch(
        matchId: Int,
        teamSide: String
    ): Flow<Result<Match>>
    
    fun createMatch(
        token: String,
        playgroundId: String,
        date: String,
        playersPerSide: Int,
        startTime: String,
        endTime: String,
        price: String,
        currency: String,
        gender: String,
        name: String,
        paidOnline: Int,
        refund: Int,
        about: String
    ): Flow<Result<Match>>
    
    fun getUpcomingMatchesForPlayground(
        playgroundId: String,
        limit: Int = 1
    ): Flow<Result<List<Match>>>
    
    fun cancelMatch(
        matchId: Int
    ): Flow<Result<Unit>>
}
