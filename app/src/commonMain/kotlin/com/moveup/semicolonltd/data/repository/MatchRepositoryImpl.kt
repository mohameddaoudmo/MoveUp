package com.moveup.semicolonltd.data.repository

import com.moveup.semicolonltd.data.remote.api.ApiService
import com.moveup.semicolonltd.data.remote.dto.toDomain
import com.moveup.semicolonltd.domain.model.Match
import com.moveup.semicolonltd.domain.model.PaginatedMatches
import com.moveup.semicolonltd.domain.model.Pagination
import com.moveup.semicolonltd.domain.repository.MatchFilters
import com.moveup.semicolonltd.domain.repository.MatchRepository
import com.moveup.semicolonltd.domain.repository.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart

@org.koin.core.annotation.Single
class MatchRepositoryImpl constructor(
    private val apiService: ApiService,
    private val userPreferencesManager: com.moveup.semicolonltd.data.local.UserPreferencesManager
) : MatchRepository {

    override fun getNearbyMatches(
        latitude: Double,
        longitude: Double,
        limit: Int
    ): Flow<Result<List<Match>>> = flow {
        // Emit loading state — show shimmer until the API responds
        emit(Result.Loading)

        try {
            // Fetch fresh data from network first (correct by-distance order from API)
            try {
                val response = apiService.getNearbyMatches(latitude, longitude)
                if (response.status == 200) {
                    val matches = response.data.map { it.toDomain() }

                    // Update cache for future offline use
                    // Emit fresh API data (already sorted by distance from the server)
                    emit(Result.Success(matches.take(limit)))
                } else {
                    emit(Result.Error(Exception("Failed to fetch matches: ${response.message}")))
                }
            } catch (e: Exception) {
                emit(Result.Error(e))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun getAllMatches(
        page: Int,
        filters: MatchFilters
    ): Flow<Result<PaginatedMatches>> = flow {
        emit(Result.Loading)
        
        try {
            if (!filters.query.isNullOrBlank()) {
                // Use new search endpoint
                val response = apiService.searchMatches(
                    query = filters.query,
                    latitude = filters.latitude,
                    longitude = filters.longitude,
                    page = page,
                    limit = filters.limit
                )

                if (response.status == 200) {
                    val matches = response.data.data.map { it.toDomain() }
                    val paginationDto = response.pagination
                    
                    val pagination = if (paginationDto != null) {
                        Pagination(
                            total = paginationDto.total,
                            lastPage = paginationDto.lastPage,
                            totalPages = paginationDto.totalPages,
                            perPage = paginationDto.perPage,
                            currentPage = paginationDto.currentPage,
                            nextPageUrl = paginationDto.nextPageUrl,
                            prevPageUrl = paginationDto.prevPageUrl
                        )
                    } else {
                        Pagination(
                            total = matches.size,
                            lastPage = 1,
                            totalPages = 1,
                            perPage = matches.size,
                            currentPage = page,
                            nextPageUrl = null,
                            prevPageUrl = null
                        )
                    }
                    
                    emit(Result.Success(PaginatedMatches(matches, pagination)))
                } else {
                    emit(Result.Error(Exception("Failed to search matches: ${response.message}")))
                }
            } else {
                // Use standard index endpoint
                val response = apiService.getAllMatches(
                    page = page,
                    query = filters.query,
                    sortBy = filters.sortBy,
                    sortOrder = filters.sortOrder,
                    playersPerSide = filters.playersPerSide,
                    price = filters.price,
                    startTime = filters.startTime,
                    endTime = filters.endTime,
                    limit = filters.limit,
                    latitude = filters.latitude,
                    longitude = filters.longitude
                )
                
                if (response.status == 200) {
                    val matches = response.data.data.map { it.toDomain() }
                    val paginationDto = response.data.pagination
                    
                    val pagination = if (paginationDto != null) {
                        Pagination(
                            total = paginationDto.total,
                            lastPage = paginationDto.lastPage,
                            totalPages = paginationDto.totalPages,
                            perPage = paginationDto.perPage,
                            currentPage = paginationDto.currentPage,
                            nextPageUrl = paginationDto.nextPageUrl,
                            prevPageUrl = paginationDto.prevPageUrl
                        )
                    } else {
                        Pagination(
                            total = matches.size,
                            lastPage = 1,
                            totalPages = 1,
                            perPage = matches.size,
                            currentPage = page,
                            nextPageUrl = null,
                            prevPageUrl = null
                        )
                    }
                    
                    emit(Result.Success(PaginatedMatches(matches, pagination)))
                } else {
                    emit(Result.Error(Exception("Failed to fetch matches: ${response.message}")))
                }
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun getMatchById(id: String): Flow<Result<Match>> = flow {
        emit(Result.Loading)
        
        try {
            val response = apiService.getMatchDetails(id)
            
            if (response.status == 200) {
                val match = response.data.toDomain()
                emit(Result.Success(match))
            } else {
                emit(Result.Error(Exception("Failed to fetch match details: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun createMatch(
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
    ): Flow<Result<Match>> = flow {
        emit(Result.Loading)
        try {
            val response = apiService.createMatch(
                token = if (token.startsWith("Bearer ")) token else "Bearer $token",
                playgroundId = playgroundId,
                date = date,
                playersPerSide = playersPerSide,
                startTime = startTime,
                endTime = endTime,
                price = price,
                currency = currency,
                gender = gender,
                name = name,
                paidOnline = paidOnline,
                refund = refund,
                about = about
            )
            if (response.status == 200 || response.status == 201) {
                emit(Result.Success(response.data.toDomain()))
            } else {
                emit(Result.Error(Exception("Failed to create match: ${response.message}")))
            }
        } catch (e: Exception) {
            val errorMessage = e.message ?: "Failed to create match. Please try again."
            emit(Result.Error(Exception(errorMessage)))
        }
    }.onStart {
        emit(Result.Loading)
    }
    
    override fun joinMatch(
        matchId: Int,
        teamSide: String
    ): Flow<Result<Match>> = flow {
        emit(Result.Loading)
        try {
            val token = userPreferencesManager.authToken.first() ?: throw Exception("No authentication token found")
            
            val request = com.moveup.semicolonltd.data.remote.dto.JoinMatchRequestDto(
                matchId = matchId,
                teamSide = teamSide
            )
            
            val response = apiService.joinMatch(
                token = if (token.startsWith("Bearer ")) token else "Bearer $token",
                request = request
            )
            
            if (response.status == 200) {
                val match = response.data?.toDomain()
                if (match != null) {
                    emit(Result.Success(match))
                } else {
                    emit(Result.Error(Exception("Join match succeeded but no data was returned.")))
                }
            } else {
                // Parse error message from response
                val serverError = response.error?.firstOrNull() ?: ""
                val errorMessage = when {
                    response.status == 407 || 
                    serverError.contains("balance", ignoreCase = true) ||
                    serverError.contains("fund", ignoreCase = true) ||
                    response.message.contains("balance", ignoreCase = true) ->
                        "INSUFFICIENT_FUNDS"
                    response.message.contains("match_is_closed_or_already_started", ignoreCase = true) -> 
                        "This match is closed or already started. You cannot join at this time."
                    response.message.contains("Invalid credentials", ignoreCase = true) ||
                    response.message.contains("بيانات الاعتماد غير صالحة") -> 
                        "Authentication failed. Please login again."
                    response.message.contains("match is full", ignoreCase = true) ->
                        "This match is already full."
                    serverError.isNotEmpty() -> serverError
                    else -> response.message.ifEmpty { "Failed to join match. Please try again." }
                }
                emit(Result.Error(Exception(errorMessage)))
            }
        } catch (e: Exception) {
            val errorMessage = when {
                e.message?.contains("407") == true ||
                e.message?.contains("balance", ignoreCase = true) == true ||
                e.message?.contains("fund", ignoreCase = true) == true ->
                    "INSUFFICIENT_FUNDS"
                e.message?.contains("No authentication token") == true ->
                    "Please login to join matches."
                e.message?.contains("timeout", ignoreCase = true) == true ->
                    "Connection timeout. Please check your internet and try again."
                else -> e.message ?: "An error occurred. Please try again."
            }
            emit(Result.Error(Exception(errorMessage)))
        }
    }.onStart {
        emit(Result.Loading)
    }

    override fun getUpcomingMatchesForPlayground(
        playgroundId: String,
        limit: Int
    ): Flow<Result<List<Match>>> = flow {
        emit(Result.Loading)
        try {
            val response = apiService.getUpcomingMatchesForPlayground(playgroundId, limit = limit)
            if (response.status == 200) {
                val matches = response.data.data.map { it.toDomain() }
                emit(Result.Success(matches))
            } else {
                emit(Result.Error(Exception("Failed to fetch upcoming matches: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }


    override fun cancelMatch(matchId: Int): Flow<Result<Unit>> = flow {
        emit(Result.Loading)
        try {
            val token = userPreferencesManager.authToken.first() ?: throw Exception("No authentication token found")
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.cancelMatch(token = formattedToken, matchId = matchId)
            
            if (response.status == 200) {
                emit(Result.Success(Unit))
            } else {
                emit(Result.Error(Exception(response.message.ifEmpty { "Failed to cancel match" })))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

}

