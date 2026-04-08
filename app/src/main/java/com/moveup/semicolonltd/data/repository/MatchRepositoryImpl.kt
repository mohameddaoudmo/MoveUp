package com.moveup.semicolonltd.data.repository

import com.moveup.semicolonltd.data.local.dao.MatchDao
import com.moveup.semicolonltd.data.local.entity.MatchEntity
import com.moveup.semicolonltd.data.local.entity.toDomain
import com.moveup.semicolonltd.data.local.entity.toEntity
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
import javax.inject.Inject

class MatchRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val matchDao: MatchDao,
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
                android.util.Log.d("MatchRepo", "API Response status: ${response.status}")
                if (response.status == 200) {
                    val matches = response.data.map { it.toDomain() }
                    android.util.Log.d("MatchRepo", "Parsed matches count: ${matches.size}")
                    matches.forEach { android.util.Log.d("MatchRepo", "Match: ${it.id} - ${it.name}") }

                    // Update cache for future offline use
                    matchDao.clearAllMatches()
                    matchDao.insertMatches(matches.map { it.toEntity() })

                    // Emit fresh API data (already sorted by distance from the server)
                    emit(Result.Success(matches.take(limit)))
                } else {
                    android.util.Log.e("MatchRepo", "API Error: ${response.message}")
                    // Network call failed — fall back to cache so the screen isn't empty
                    val cachedMatches = matchDao.getNearbyMatches(limit).first()
                    if (cachedMatches.isNotEmpty()) {
                        emit(Result.Success(cachedMatches.map { it.toDomain() }))
                    } else {
                        emit(Result.Error(Exception("Failed to fetch matches: ${response.message}")))
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("MatchRepo", "Exception fetching matches", e)
                // Network error — fall back to cache
                val cachedMatches = matchDao.getNearbyMatches(limit).first()
                if (cachedMatches.isNotEmpty()) {
                    emit(Result.Success(cachedMatches.map { it.toDomain() }))
                } else {
                    emit(Result.Error(e))
                }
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
                token = "Bearer $token",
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
            val errorMessage = if (e is retrofit2.HttpException) {
                parseErrorBody(e)
            } else {
                e.message ?: "Failed to create match. Please try again."
            }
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
                token = "Bearer $token",
                request = request
            )
            
            if (response.status == 200) {
                emit(Result.Success(response.data.toDomain()))
            } else {
                // Parse error message from response
                val errorMessage = when {
                    response.message.contains("match_is_closed_or_already_started", ignoreCase = true) -> 
                        "This match is closed or already started. You cannot join at this time."
                    response.message.contains("Invalid credentials", ignoreCase = true) ||
                    response.message.contains("بيانات الاعتماد غير صالحة") -> 
                        "Authentication failed. Please login again."
                    response.message.contains("match is full", ignoreCase = true) ->
                        "This match is already full."
                    else -> response.message.ifEmpty { "Failed to join match. Please try again." }
                }
                emit(Result.Error(Exception(errorMessage)))
            }
        } catch (e: Exception) {
            val errorMessage = if (e is retrofit2.HttpException) {
                if (e.code() == 407) {
                    "INSUFFICIENT_FUNDS"
                } else {
                    parseErrorBody(e)
                }
            } else if (e is java.net.ProtocolException && e.message?.contains("407") == true) {
                "INSUFFICIENT_FUNDS"
            } else {
                 when {
                    e.message?.contains("No authentication token") == true -> 
                        "Please login to join matches."
                    e.message?.contains("timeout", ignoreCase = true) == true -> 
                        "Connection timeout. Please check your internet and try again."
                    else -> e.message ?: "An error occurred. Please try again."
                }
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
            val response = apiService.cancelMatch(token = "Bearer $token", matchId = matchId)
            
            if (response.status == 200) {
                emit(Result.Success(Unit))
            } else {
                emit(Result.Error(Exception(response.message.ifEmpty { "Failed to cancel match" })))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    private fun parseErrorBody(e: retrofit2.HttpException): String {
        return try {
            val errorBody = e.response()?.errorBody()?.string()
            if (errorBody != null) {
                val jsonObject = org.json.JSONObject(errorBody)
                // Try to get "error" array or string
                val error = jsonObject.opt("error")
                val rawMessage = when (error) {
                    is org.json.JSONArray -> error.optString(0)
                    is String -> error
                    else -> jsonObject.optString("message")
                }

                // Strip known prefixes (e.g. "messages.Playground is booked...")
                val message = rawMessage.removePrefix("messages.").trim()

                // Translate known error keys if needed
                if (message.contains("match_is_closed_or_already_started")) {
                    "This match is closed or already started."
                } else if (message.contains("match is full")) {
                    "This match is already full."
                } else {
                    message.ifEmpty { "An unexpected error occurred." }
                }
            } else {
                e.message() ?: "An unexpected error occurred."
            }
        } catch (ex: Exception) {
            e.message() ?: "An error occurred."
        }
    }
}
