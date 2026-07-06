package com.moveup.semicolonltd.domain.repository

import com.moveup.semicolonltd.domain.model.PaginatedPlaygrounds
import com.moveup.semicolonltd.domain.model.Playground
import kotlinx.coroutines.flow.Flow

data class PlaygroundFilters(
    val query: String? = null,
    val longitude: Double? = null,
    val latitude: Double? = null,
    val address: String? = null,
    val city: String? = null,
    val categoryId: Int? = null,
    val ownerId: Int? = null,
    val radius: String? = null,
    val surfaceType: String? = null,
    val playersPerSide: Int? = null,
    val accessibility: String? = null,
    val sortOrder: String? = null
)

interface PlaygroundRepository {
    fun getNearbyPlaygrounds(
        latitude: Double,
        longitude: Double,
        limit: Int = 5
    ): Flow<Result<List<Playground>>>
    
    fun getAllPlaygrounds(
        page: Int,
        limit: Int = 20,
        filters: PlaygroundFilters = PlaygroundFilters()
    ): Flow<Result<PaginatedPlaygrounds>>

    fun searchPlaygrounds(
        query: String,
        page: Int = 1,
        limit: Int = 20
    ): Flow<Result<PaginatedPlaygrounds>>

    fun getPlaygroundDetails(
        id: String
    ): Flow<Result<Playground>>

    fun getMyActivePlaygrounds(token: String): Flow<Result<PaginatedPlaygrounds>>
    
    fun getMyInactivePlaygrounds(token: String): Flow<Result<PaginatedPlaygrounds>>
    
    fun deactivatePlayground(token: String, id: String): Flow<Result<Playground>>
    
    fun activatePlayground(token: String, id: String): Flow<Result<Playground>>
    
    fun deletePlayground(token: String, id: String): Flow<Result<Playground>>

    suspend fun uploadMedia(token: String, imageBytes: ByteArray, imageFilename: String = "media.jpg"): Result<com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto>

    suspend fun createPlayground(token: String, params: Map<String, String>, imageBytes: ByteArray? = null, imageFilename: String? = null): Result<com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto>

    suspend fun updatePlayground(token: String, id: String, params: Map<String, String>, imageBytes: ByteArray? = null, imageFilename: String? = null): Result<com.moveup.semicolonltd.data.remote.dto.MediaUploadResponseDto>

    fun getReviews(
        page: Int,
        limit: Int = 15,
        reviewableType: String = "playground",
        reviewableId: String? = null,
        userId: Int? = null
    ): Flow<Result<com.moveup.semicolonltd.domain.model.PaginatedReviews>>

    fun getUpcomingMatches(
        playgroundId: String,
        page: Int,
        limit: Int = 5
    ): Flow<Result<com.moveup.semicolonltd.domain.model.PaginatedMatches>>

    suspend fun addReview(
        userId: Int,
        comment: String,
        rating: String?,
        reviewableId: Int,
        reviewableType: String
    ): Result<com.moveup.semicolonltd.domain.model.Review>
}
