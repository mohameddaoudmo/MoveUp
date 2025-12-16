package com.example.moveup.domain.repository

import com.example.moveup.domain.model.PaginatedPlaygrounds
import com.example.moveup.domain.model.Playground
import kotlinx.coroutines.flow.Flow

interface PlaygroundRepository {
    fun getNearbyPlaygrounds(
        latitude: Double,
        longitude: Double,
        limit: Int = 5
    ): Flow<Result<List<Playground>>>
    
    fun getAllPlaygrounds(
        page: Int,
        limit: Int = 20
    ): Flow<Result<PaginatedPlaygrounds>>
}
