package com.moveup.semicolonltd.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class LocationsResponseDto(
    val message: String,
    val data: LocationsData
)

@Serializable
data class LocationsData(
    val data: List<LocationItemDto>
)

@Serializable
data class LocationItemDto(
    val id: Int,
    val name: String
)
