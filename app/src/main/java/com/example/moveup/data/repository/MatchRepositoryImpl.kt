package com.example.moveup.data.repository

import com.example.moveup.data.local.dao.MatchDao
import com.example.moveup.data.local.entity.MatchEntity
import com.example.moveup.data.local.entity.toDomain
import com.example.moveup.data.local.entity.toEntity
import com.example.moveup.data.remote.api.ApiService
import com.example.moveup.data.remote.dto.toDomain
import com.example.moveup.domain.model.Match
import com.example.moveup.domain.model.PaginatedMatches
import com.example.moveup.domain.model.Pagination
import com.example.moveup.domain.repository.MatchFilters
import com.example.moveup.domain.repository.MatchRepository
import com.example.moveup.domain.repository.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

class MatchRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val matchDao: MatchDao
) : MatchRepository {

    override fun getNearbyMatches(
        latitude: Double,
        longitude: Double,
        limit: Int
    ): Flow<Result<List<Match>>> = flow {
        // Emit loading state
        emit(Result.Loading)
        
        try {
            // First, try to get cached data ONCE (not continuously!)
            val cachedMatches = matchDao.getNearbyMatches(limit).first()
            
            if (cachedMatches.isNotEmpty()) {
                // Emit cached data immediately
                emit(Result.Success(cachedMatches.map { it.toDomain() }))
            }
            
            // Then fetch fresh data from network
            try {
                val response = apiService.getNearbyMatches(latitude, longitude)
                if (response.status == 200) {
                    val matches = response.data.map { it.toDomain() }
                    
                    // Update cache
                    matchDao.clearAllMatches()
                    matchDao.insertMatches(matches.map { it.toEntity() })
                    
                    // Emit fresh data
                    emit(Result.Success(matches.take(limit)))
                } else {
                    // If network call failed but we have cache, keep cache
                    if (cachedMatches.isEmpty()) {
                        emit(Result.Error(Exception("Failed to fetch matches: ${response.message}")))
                    }
                }
            } catch (e: Exception) {
                // Network error - if we have cache, we already emitted it
                if (cachedMatches.isEmpty()) {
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
            // For paginated data, we fetch from network directly
            val response = apiService.getAllMatches(
                page = page,
                sortBy = filters.sortBy,
                sortOrder = filters.sortOrder,
                playersPerSide = filters.playersPerSide,
                price = filters.price,
                startTime = filters.startTime,
                endTime = filters.endTime,
                limit = filters.limit
            )
            
            if (response.status == 200) {
                val matches = response.data.data.map { it.toDomain() }
                val paginationDto = response.data.pagination
                
                // Map pagination from DTO, or use defaults if null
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
                    // Fallback pagination if API doesn't provide it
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
                
                val paginatedMatches = PaginatedMatches(
                    matches = matches,
                    pagination = pagination
                )
                
                emit(Result.Success(paginatedMatches))
            } else {
                emit(Result.Error(Exception("Failed to fetch matches: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun getMatchDetails(matchId: String): Flow<Result<Match>> = flow {
        emit(Result.Loading)
        
        try {
            val response = apiService.getMatchDetails(matchId)
            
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
}
