package com.moveup.semicolonltd.data.repository

import com.moveup.semicolonltd.data.remote.api.ApiService
import com.moveup.semicolonltd.data.remote.dto.toDomain
import com.moveup.semicolonltd.domain.model.PaginatedPlaygrounds
import com.moveup.semicolonltd.domain.model.Pagination
import com.moveup.semicolonltd.domain.model.Playground
import com.moveup.semicolonltd.domain.repository.PlaygroundRepository
import com.moveup.semicolonltd.domain.repository.Result
import com.moveup.semicolonltd.util.LocationHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

import com.moveup.semicolonltd.data.remote.dto.PlaygroundDetailsResponseDto

@org.koin.core.annotation.Single
class PlaygroundRepositoryImpl constructor(
    private val apiService: ApiService,
    private val locationHelper: LocationHelper,

    ) : PlaygroundRepository {

    override fun getNearbyPlaygrounds(
        latitude: Double,
        longitude: Double,
        limit: Int
    ): Flow<Result<List<Playground>>> = flow {
        emit(Result.Loading)
        
        try {
            val response = apiService.getNearbyPlaygrounds(latitude, longitude)
            if (response.status == 200) {
                val playgrounds = response.data.map { it.toDomain() }
                emit(Result.Success(playgrounds.take(limit)))
            } else {
                emit(Result.Error(Exception("Failed to fetch playgrounds: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun getAllPlaygrounds(
        page: Int,
        limit: Int,
        filters: com.moveup.semicolonltd.domain.repository.PlaygroundFilters
    ): Flow<Result<PaginatedPlaygrounds>> = flow {

        val location = if (locationHelper.hasLocationPermission()) {
            locationHelper.getCurrentLocation() ?: locationHelper.getDefaultLocation()
        } else {
            locationHelper.getDefaultLocation()
        }
        emit(Result.Loading)

        try {
            // Use getAllPlaygrounds for all filtering including name search to support combined filters
            // filters.query maps to 'name' parameter in getAllPlaygrounds
            val response = apiService.getAllPlaygrounds(
                page = page,
                limit = limit,
                longitude = location.longitude,
                latitude = location.latitude,
                name = filters.query,
                address = filters.address,
                city = filters.city,
                categoryId = filters.categoryId,
                ownerId = filters.ownerId,
                accessibility = filters.accessibility,
                sortOrder = filters.sortOrder
            )
            
            if (response.status == 200) {
                val playgrounds = response.data.data.map { it.toDomain() }
                val paginationDto = response.pagination
                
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
                        total = playgrounds.size,
                        lastPage = 1,
                        totalPages = 1,
                        perPage = playgrounds.size,
                        currentPage = page,
                        nextPageUrl = null,
                        prevPageUrl = null
                    )
                }
                
                val paginatedPlaygrounds = PaginatedPlaygrounds(
                    playgrounds = playgrounds,
                    pagination = pagination
                )
                
                emit(Result.Success(paginatedPlaygrounds))
            } else {
                emit(Result.Error(Exception("Failed to fetch playgrounds: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun searchPlaygrounds(
        query: String,
        page: Int,
        limit: Int
    ): Flow<Result<PaginatedPlaygrounds>> = flow {
        val location = if (locationHelper.hasLocationPermission()) {
            locationHelper.getCurrentLocation() ?: locationHelper.getDefaultLocation()
        } else {
            locationHelper.getDefaultLocation()
        }
        emit(Result.Loading)
        try {
            val response = apiService.searchPlaygrounds(
                query = query,
                longitude =location.longitude ,
                latitude =location.latitude ,
                page = page,
                limit = limit
            )

            if (response.status == 200) {
                val playgrounds = response.data.data.map { it.toDomain() }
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
                        total = playgrounds.size,
                        lastPage = 1,
                        totalPages = 1,
                        perPage = playgrounds.size,
                        currentPage = page,
                        nextPageUrl = null,
                        prevPageUrl = null
                    )
                }

                val paginatedPlaygrounds = PaginatedPlaygrounds(
                    playgrounds = playgrounds,
                    pagination = pagination
                )

                emit(Result.Success(paginatedPlaygrounds))
            } else {
                emit(Result.Error(Exception("Failed to search playgrounds: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun getPlaygroundDetails(id: String): Flow<Result<com.moveup.semicolonltd.domain.model.Playground>> = flow {
        emit(Result.Loading)
        try {
            val response = apiService.getPlaygroundDetails(id)
            if (response.status == 200 && response.data != null) {
                emit(Result.Success(response.data.toDomain()))
            } else {
                emit(Result.Error(Exception("Failed to fetch playground details: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun getMyActivePlaygrounds(token: String): Flow<Result<PaginatedPlaygrounds>> = flow {
        emit(Result.Loading)
        try {
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.getMyActivePlaygrounds(formattedToken)
            if (response.status == 200) {
                val playgrounds = response.data.data.map { it.toDomain() }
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
                    Pagination(playgrounds.size, 1, 1, playgrounds.size, 1, null, null)
                }
                emit(Result.Success(PaginatedPlaygrounds(playgrounds, pagination)))
            } else {
                emit(Result.Error(Exception("Failed to fetch active playgrounds: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun getMyInactivePlaygrounds(token: String): Flow<Result<PaginatedPlaygrounds>> = flow {
        emit(Result.Loading)
        try {
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.getMyInactivePlaygrounds(formattedToken)
            if (response.status == 200) {
                val playgrounds = response.data.data.map { it.toDomain() }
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
                    Pagination(playgrounds.size, 1, 1, playgrounds.size, 1, null, null)
                }
                emit(Result.Success(PaginatedPlaygrounds(playgrounds, pagination)))
            } else {
                emit(Result.Error(Exception("Failed to fetch inactive playgrounds: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun deactivatePlayground(token: String, id: String): Flow<Result<Playground>> = flow {
        emit(Result.Loading)
        try {
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.deactivatePlayground(formattedToken, id)
            if (response.status == 200 && response.data != null) {
                emit(Result.Success(response.data.toDomain()))
            } else {
                val errorMsg = response.error?.firstOrNull() ?: response.message ?: "Unknown error"
                emit(Result.Error(Exception(errorMsg)))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun activatePlayground(token: String, id: String): Flow<Result<Playground>> = flow {
        emit(Result.Loading)
        try {
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.activatePlayground(formattedToken, id)
            if (response.status == 200 && response.data != null) {
                emit(Result.Success(response.data.toDomain()))
            } else {
                val errorMsg = response.error?.firstOrNull() ?: response.message ?: "Unknown error"
                emit(Result.Error(Exception(errorMsg)))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun deletePlayground(token: String, id: String): Flow<Result<Playground>> = flow {
        emit(Result.Loading)
        try {
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.deletePlayground(formattedToken, id)
            if (response.status == 200 && response.data != null) {
                emit(Result.Success(response.data.toDomain()))
            } else {
                val errorMsg = response.error?.firstOrNull() ?: response.message ?: "Unknown error"
                emit(Result.Error(Exception(errorMsg)))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override suspend fun uploadMedia(token: String, imageBytes: ByteArray, imageFilename: String): Result<com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto> {
        return try {
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.uploadPlaygroundMedia(formattedToken, imageBytes, imageFilename)
            if (response.status == 200) {
                Result.Success(response)
            } else {
                Result.Error(Exception("Upload failed: ${response.message}"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun createPlayground(token: String, params: Map<String, String>, imageBytes: ByteArray?, imageFilename: String?): Result<com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto> {
        return try {
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.createPlayground(formattedToken, params, imageBytes, imageFilename)
            if (response.status == 200) {
                Result.Success(response)
            } else {
                Result.Error(Exception("Create playground failed: ${response.message}"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun updatePlayground(token: String, id: String, params: Map<String, String>, imageBytes: ByteArray?, imageFilename: String?): Result<com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto> {
        return try {
            val formattedToken = if (token.startsWith("Bearer ")) token else "Bearer $token"
            val response = apiService.updatePlayground(formattedToken, id, params, imageBytes, imageFilename)
            if (response.status == 200) {
                Result.Success(response)
            } else {
                Result.Error(Exception("Update playground failed: ${response.message}"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override fun getReviews(
        page: Int,
        limit: Int,
        reviewableType: String,
        reviewableId: String?,
        userId: Int?
    ): Flow<Result<com.moveup.semicolonltd.domain.model.PaginatedReviews>> = flow {
        emit(Result.Loading)
        try {
            val response = apiService.getReviews(
                page = page,
                limit = limit,
                reviewableType = reviewableType,
                reviewableId = reviewableId,
                userId = userId
            )
            
            if (response.status == 200) {
                val reviews = response.data.reviews.map { it.toDomain() }
                val paginationDto = response.pagination
                
                val pagination = Pagination(
                    total = paginationDto.total,
                    lastPage = paginationDto.lastPage,
                    totalPages = paginationDto.totalPages,
                    perPage = paginationDto.perPage,
                    currentPage = paginationDto.currentPage,
                    nextPageUrl = paginationDto.nextPageUrl,
                    prevPageUrl = paginationDto.prevPageUrl
                )
                
                emit(Result.Success(com.moveup.semicolonltd.domain.model.PaginatedReviews(reviews, pagination)))
            } else {
                emit(Result.Error(Exception("Failed to fetch reviews: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override fun getUpcomingMatches(
        playgroundId: String,
        page: Int,
        limit: Int
    ): Flow<Result<com.moveup.semicolonltd.domain.model.PaginatedMatches>> = flow {

        emit(Result.Loading)
        try {
            val response = apiService.getUpcomingMatchesForPlayground(
                playgroundId = playgroundId,
                page = page,
                limit = limit
            )
            
            if (response.status == 200) {
                val matches = response.data.data.map { it.toDomain() }
                val paginationDto = response.data.pagination 
                
                // PaginationDto is nullable in PaginatedDataDto? Actually let's check MatchDto.kt again.
                // In MatchDto.kt: 
                // data class PaginatedDataDto(
                //    @SerializedName("data") val data: List<MatchDto>,
                //    @SerializedName("pagination") val pagination: PaginationDto?
                // )
                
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
                
                emit(Result.Success(com.moveup.semicolonltd.domain.model.PaginatedMatches(matches, pagination)))
            } else {
                 emit(Result.Error(Exception("Failed to fetch upcoming matches: ${response.message}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    override suspend fun addReview(
        userId: Int,
        comment: String,
        rating: String?,
        reviewableId: Int,
        reviewableType: String
    ): Result<com.moveup.semicolonltd.domain.model.Review> {
        return try {
            val response = apiService.addReview(
                com.moveup.semicolonltd.data.remote.dto.AddReviewRequestDto(
                    userId = userId,
                    comment = comment,
                    rating = rating,
                    reviewableId = reviewableId,
                    reviewableType = reviewableType
                )
            )
            // Manual mapping since extension might be missing or private
            val dto = response.data
            val userDto = dto.user
            
            // Map UserDto to Domain User
            val userDomain = com.moveup.semicolonltd.domain.model.User(
                id = userDto.id,
                name = (userDto.firstName ?: "") + " " + (userDto.lastName ?: "") + (if (userDto.firstName == null && userDto.lastName == null) userDto.name ?: "" else ""),
                nickName = userDto.nickName,
                email = userDto.email,
                role = userDto.role?.name ?: "player",
                image = userDto.image,
                latitude = userDto.latitude?.toDoubleOrNull(),
                longitude = userDto.longitude?.toDoubleOrNull(),
                phone = userDto.phone,
                dateOfBirth = userDto.dateOfBirth,
                gender = userDto.gender,
                balance = userDto.balance,
                currency = userDto.currency,
                selfRanking = userDto.selfRanking,
                gamesPlayed = userDto.gamesPlayed,
                reliabilityScore = userDto.reliabilityScore,
                bio = userDto.bio,
                nationality = userDto.nationality,
                location = userDto.location?.name,
                category = userDto.category?.name
            )

            // Map ReviewDto to Domain Review
            val reviewDomain = com.moveup.semicolonltd.domain.model.Review(
                id = dto.id,
                user = userDomain,
                rating = dto.rating,
                comment = dto.comment,
                reviewType = dto.reviewType ?: "user",
                createdAt = dto.createdAt ?: "",
                reviewable = null
            )
            
            Result.Success(reviewDomain)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

}
