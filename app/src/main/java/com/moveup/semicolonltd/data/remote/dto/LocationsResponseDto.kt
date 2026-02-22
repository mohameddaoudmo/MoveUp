package com.moveup.semicolonltd.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LocationsResponseDto(
    val message: String,
    val data: LocationsData
)

data class LocationsData(
    val data: List<LocationItemDto>
)

data class LocationItemDto(
    val id: Int,
    val name: String
)
