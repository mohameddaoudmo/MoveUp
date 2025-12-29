package com.example.moveup.domain.repository

import com.example.moveup.domain.model.PaginatedPlaygrounds
import com.example.moveup.domain.model.Playground
import kotlinx.coroutines.flow.Flow

data class PlaygroundFilters(
    val query: String? = null,
    val address: String? = null,
    val city: String? = null,
    val categoryId: Int? = null,
    val ownerId: Int? = null,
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

    fun getPlaygroundDetails(
        id: String
    ): Flow<Result<Playground>>
}
